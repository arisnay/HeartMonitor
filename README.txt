HeartMonitor - minimal skeleton (mobile + wear)

Cómo usar:
- Abrir el proyecto en Android Studio (File > Open... > /path/to/HeartMonitor)
- Construir e instalar el módulo 'wear' en tu reloj Wear OS y 'mobile' en tu teléfono
- En el reloj: abrir la app y presionar "Iniciar Sensor"
- Revisa el teléfono; recibirá mensajes en /heartRate y mostrará el valor

NOTAS:
- Este es un esqueleto para comenzar. Revisa permisos en tiempo de ejecución para BODY_SENSORS en wear (si aplica).
- Ajusta versiones de gradle/plugin según tu Android Studio.
