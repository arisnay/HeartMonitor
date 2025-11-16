package com.example.heartmonitor

import android.content.Intent
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService

class WearMessageService : WearableListenerService() {
    override fun onMessageReceived(event: MessageEvent) {
        if (event.path == "/heartRate") {
            val bpm = String(event.data)
            val intent = Intent("heartRate")
            intent.putExtra("bpm", bpm)
            sendBroadcast(intent)
        }
    }
}
