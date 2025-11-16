package com.example.heartmonitor

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View // Necesario para cambiar la visibilidad
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.heartmonitor.databinding.ActivityMainBinding
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MainActivity : AppCompatActivity() {

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                startHeartRateService()
            } else {
                Toast.makeText(this, "Permiso de sensores corporales denegado.", Toast.LENGTH_LONG).show()
            }
        }

    private lateinit var binding: ActivityMainBinding
    private var lastHeartRate: Float = 0.0f // Variable para guardar el último valor

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnStart.setOnClickListener {
            checkAndRequestPermission()
        }

        // Lógica para el nuevo botón de enviar
        binding.btnSend.setOnClickListener {
            if (lastHeartRate > 0) {
                sendHeartRateToPhone(lastHeartRate)
            } else {
                Toast.makeText(this, "Aún no hay datos de latidos.", Toast.LENGTH_SHORT).show()
            }
        }

        // Observamos los datos del servicio
        HeartRateService.heartRateLive.observe(this) { rate ->
            lastHeartRate = rate // Guardamos el valor
            binding.tvHeartRate.text = "Latidos: ${rate.toInt()} bpm"

            // Hacemos visible el botón de enviar solo si hay datos
            if (rate > 0) {
                binding.btnSend.visibility = View.VISIBLE
            }
        }
    }

    // EN LA MainActivity.kt DEL RELOJ (módulo wear)
    private fun sendHeartRateToPhone(bpm: Float) {
        // Mostramos un Toast inmediato para saber que el botón funciona
        Toast.makeText(this, "Intentando enviar...", Toast.LENGTH_SHORT).show()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Obtenemos la lista de nodos (dispositivos) conectados
                val nodes = Wearable.getNodeClient(applicationContext).connectedNodes.await()

                // ----- ¡ESTA ES LA PARTE IMPORTANTE DEL DIAGNÓSTICO! -----
                if (nodes.isEmpty()) {
                    // Si la lista de nodos está vacía, el reloj NO VE AL TELÉFONO.
                    launch(Dispatchers.Main) {
                        Toast.makeText(applicationContext, "ERROR: No se encontró ningún teléfono conectado.", Toast.LENGTH_LONG).show()
                    }
                    return@launch // Detenemos la ejecución aquí
                }

                // Si llegamos aquí, el reloj SÍ ve al teléfono.
                launch(Dispatchers.Main) {
                    Toast.makeText(applicationContext, "Teléfono encontrado. Enviando ${bpm.toInt()} bpm...", Toast.LENGTH_LONG).show()
                }

                // Procedemos a enviar el mensaje a cada nodo encontrado
                for (node in nodes) {
                    Wearable.getMessageClient(applicationContext)
                        .sendMessage(node.id, "/heartRate", bpm.toString().toByteArray())
                        .await()
                }

            } catch (e: Exception) {
                // Si ocurre cualquier otro error durante el envío, lo mostramos
                launch(Dispatchers.Main) {
                    Toast.makeText(applicationContext, "Excepción al enviar: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }


    private fun checkAndRequestPermission() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.BODY_SENSORS
            ) == PackageManager.PERMISSION_GRANTED -> {
                startHeartRateService()
            }
            shouldShowRequestPermissionRationale(Manifest.permission.BODY_SENSORS) -> {
                requestPermissionLauncher.launch(Manifest.permission.BODY_SENSORS)
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.BODY_SENSORS)
            }
        }
    }

    private fun startHeartRateService() {
        Toast.makeText(this, "Iniciando sensor...", Toast.LENGTH_SHORT).show()
        startService(Intent(this, HeartRateService::class.java))
    }
}
    