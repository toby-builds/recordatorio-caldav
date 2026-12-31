package org.tasks.jobs

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.todoroo.astrid.alarms.AlarmService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import org.tasks.Notifier
import org.tasks.extensions.launchAsync
import org.tasks.injection.ApplicationScope
import timber.log.Timber
import javax.inject.Inject

/**
 * Recordatorio Maiz: la alarma exacta publica el aviso aqui mismo, sin pasar por WorkManager.
 * Antes solo encolaba NotificationWork y, con el telefono dormido o la app restringida, el job
 * podia correr minutos despues (el aviso de las 8:30 sonando a las 8:36).
 */
@AndroidEntryPoint
class NotificationReceiver : BroadcastReceiver() {
    @Inject lateinit var workManager: WorkManager
    @Inject lateinit var alarmService: AlarmService
    @Inject lateinit var notifier: Notifier
    @Inject @ApplicationScope lateinit var appScope: CoroutineScope

    override fun onReceive(context: Context?, intent: Intent?) {
        launchAsync(appScope) {
            try {
                val nextAlarm = alarmService.triggerAlarms {
                    notifier.triggerNotifications(it)
                }
                if (nextAlarm > 0) {
                    workManager.scheduleNotification(nextAlarm)
                }
            } catch (e: Exception) {
                Timber.e(e, "NotificationReceiver: fallo al publicar el aviso, se reintenta con WorkManager")
                workManager.triggerNotifications(expedited = true)
            }
        }
    }
}
