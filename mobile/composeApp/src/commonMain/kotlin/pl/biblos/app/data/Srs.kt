package pl.biblos.app.data

import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Planowanie powtórek algorytmem SM-2 (ten sam, którego używała wersja webowa).
 * quality: 5 – opanowane podczas nauki, 4 – „Umiem” w powtórce, 2 – „Nie umiem”.
 */
object Srs {
    fun schedule(item: ReviewItem, quality: Int, today: Long): ReviewItem {
        var reps = item.reps
        var interval = item.interval
        var ease = item.ease

        if (quality < 3) {
            reps = 0
            interval = 1
        } else {
            reps += 1
            interval = when (reps) {
                1 -> 1
                2 -> 6
                else -> max(1, (interval * ease).roundToInt())
            }
            val delta = when {
                quality >= 5 -> 0.15
                quality >= 4 -> 0.1
                else -> -0.2
            }
            ease = max(1.3, ease + delta)
        }
        return item.copy(reps = reps, interval = interval, ease = ease, due = today + interval)
    }
}
