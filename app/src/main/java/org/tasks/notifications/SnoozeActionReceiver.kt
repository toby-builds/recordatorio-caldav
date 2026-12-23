package org.tasks.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.todoroo.astrid.alarms.AlarmService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import org.tasks.extensions.launchAsync
import org.tasks.injection.ApplicationScope
import org.tasks.time.DateTimeUtils2.currentTimeMillis
import org.tasks.time.startOfMinute
import javax.inject.Inject

/**
 * Recordatorio Maiz: posponer desde la propia notificacion, sin abrir la app.
 * Cada accion de la cortina manda aqui la tarea y la hora exacta a la que debe volver.
 */
@AndroidEntryPoint
class SnoozeActionReceiver : BroadcastReceiver() {
    @Inject lateinit var alarmService: AlarmService
    @Inject @ApplicationScope lateinit var appScope: CoroutineScope

    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(EXTRA_TASK_ID, -1L)
        if (id <= 0L) {
            return
        }
        val timestamp = intent.getLongExtra(EXTRA_TIMESTAMP, 0L)
        val whenToRing = if (timestamp > 0L) timestamp else (currentTimeMillis() + DEFAULT_MINUTES).startOfMinute()
        launchAsync(appScope) {
            alarmService.snooze(whenToRing, listOf(id))
        }
    }

    companion object {
        const val EXTRA_TASK_ID = "extra_snooze_task_id"
        const val EXTRA_TIMESTAMP = "extra_snooze_timestamp"
        private const val DEFAULT_MINUTES = 15 * 60_000L
    }
}
