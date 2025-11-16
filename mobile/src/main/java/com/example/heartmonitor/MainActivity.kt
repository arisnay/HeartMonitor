package com.example.heartmonitor

import android.os.Bundle
import android.view.View
import android.widget.Toast // <-- IMPORTACIÓN AÑADIDA
import androidx.appcompat.app.AppCompatActivity
import com.example.heartmonitor.databinding.ActivityMainBinding
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.Wearable

class MainActivity : AppCompatActivity(), MessageClient.OnMessageReceivedListener {

    private lateinit var binding: ActivityMainBinding
    private var pendingHeartRate: Float = 0f // Para guardar el dato mientras se confirma

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Registrar este Activity para que escuche los mensajes del reloj
        Wearable.getMessageClient(this).addListener(this)

        // Lógica para el botón Aceptar
        binding.btnAccept.setOnClickListener {
            // Muestra el dato aceptado y oculta la notificación
            binding.tvHeartRateMobile.text = "Último dato: ${pendingHeartRate.toInt()} bpm"
            binding.groupDataReceived.visibility = View.GONE
        }

        // Lógica para el botón Rechazar
        binding.btnReject.setOnClickListener {
            // Simplemente oculta la notificación sin hacer nada más
            binding.groupDataReceived.visibility = View.GONE
            Toast.makeText(this, "Datos rechazados.", Toast.LENGTH_SHORT).show()
        }
    }

    // Esta función se ejecuta cada vez que llega un mensaje del reloj
    override fun onMessageReceived(messageEvent: MessageEvent) {
        if (messageEvent.path == "/heartRate") {
            val heartRateStr = String(messageEvent.data)
            pendingHeartRate = heartRateStr.toFloatOrNull() ?: 0f

            // En lugar de mostrarlo directamente, mostramos la notificación de confirmación
            runOnUiThread {
                binding.tvIncomingDataValue.text = "${pendingHeartRate.toInt()} bpm"
                binding.groupDataReceived.visibility = View.VISIBLE // Hacemos visible el grupo
            }
        }
    }

    override fun onDestroy() {
        // Es muy importante anular el registro del listener para evitar fugas de memoria
        Wearable.getMessageClient(this).removeListener(this)
        super.onDestroy()
    }
}
