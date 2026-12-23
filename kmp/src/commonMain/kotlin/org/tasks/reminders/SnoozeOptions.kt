package org.tasks.reminders

import org.jetbrains.compose.resources.StringResource
import org.tasks.compose.pickers.QuickPickTimes
import org.tasks.time.DateTimeUtils2.currentTimeMillis
import org.tasks.time.ONE_HOUR
import org.tasks.time.ONE_MINUTE
import org.tasks.time.startOfMinute
import tasks.kmp.generated.resources.Res
import tasks.kmp.generated.resources.date_shortcut_hour
import tasks.kmp.generated.resources.swipe_to_snooze_time_15_minutes
import tasks.kmp.generated.resources.swipe_to_snooze_time_30_minutes

data class SnoozeOption(
    val label: StringResource,
    val timestamp: Long,
)

fun snoozeOptions(
    @Suppress("UNUSED_PARAMETER") times: QuickPickTimes,
    now: Long = currentTimeMillis(),
): List<SnoozeOption> = listOf(
    SnoozeOption(Res.string.swipe_to_snooze_time_15_minutes, (now + 15 * ONE_MINUTE).startOfMinute()),
    SnoozeOption(Res.string.swipe_to_snooze_time_30_minutes, (now + 30 * ONE_MINUTE).startOfMinute()),
    SnoozeOption(Res.string.date_shortcut_hour, (now + ONE_HOUR).startOfMinute()),
)
