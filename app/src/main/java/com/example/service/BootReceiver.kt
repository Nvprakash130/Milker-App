package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.MilkerApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.d("BootReceiver", "Device reboot completed. Rescheduling milk alerts.")
            
            val appContainer = (context.applicationContext as MilkerApplication).container
            val repository = appContainer.repository
            val scheduler = ReminderScheduler(context)

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val settings = repository.getSettings().first()
                    scheduler.rescheduleAll(settings)
                } catch (e: Exception) {
                    Log.e("BootReceiver", "Error while rescheduling on boot", e)
                }
            }
        }
    }
}
