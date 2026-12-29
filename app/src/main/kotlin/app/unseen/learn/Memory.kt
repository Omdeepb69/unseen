package app.unseen.learn

import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/** What we believe about one card in the learner's memory. Times are in days since the epoch. */
data class Recall(val stability: Double, val difficulty: Double, val last: Double, val due: Double, val reps: Int, val lapses: Int)

enum class Grade(val label: String) { MISSED("Missed it"), HARD("Struggled"), GOOD("Knew it"), EASY("Instantly") }

/** FSRS-6 with its published default weights. See docs/RESEARCH.md. */
object Memory {
    private val w = doubleArrayOf(0.212, 1.2931, 2.3065, 8.2956, 6.4133, 0.8334, 3.0194, 0.001, 1.8722, 0.1666, 0.796, 1.4835, 0.0614,
        0.2629, 1.6483, 0.6014, 1.8729, 0.5425, 0.0912, 0.0658, 0.1542)
    private val decay = -w[20]
    private val factor = 0.9.pow(1 / decay) - 1
    const val TARGET = 0.9

    /** Probability of recalling the card now. */
    fun chance(r: Recall, now: Double) = (1 + factor * max(0.0, now - r.last) / r.stability).pow(decay)

    fun interval(stability: Double, target: Double = TARGET) =
        (stability / factor * (target.pow(1 / decay) - 1)).roundToInt().coerceIn(1, 3650)

    private fun startDifficulty(g: Int) = w[4] - exp(w[5] * (g - 1)) + 1

    fun review(old: Recall?, grade: Grade, now: Double): Recall {
        val g = grade.ordinal + 1
        if (old == null) return finish(w[g - 1], startDifficulty(g).coerceIn(1.0, 10.0), now, 1, if (g == 1) 1 else 0, g)
        val delta = -(w[6] * (g - 3))
        val damped = old.difficulty + (10 - old.difficulty) * delta / 9
        val difficulty = (w[7] * startDifficulty(4) + (1 - w[7]) * damped).coerceIn(1.0, 10.0)
        val s = old.stability
        val stability = if (now - old.last < 1.0) {
            val change = exp(w[17] * (g - 3 + w[18])) * s.pow(-w[19])
            s * if (g >= 2) max(change, 1.0) else change
        } else {
            val r = chance(old, now)
            if (g == 1) min(w[11] * old.difficulty.pow(-w[12]) * ((s + 1).pow(w[13]) - 1) * exp((1 - r) * w[14]), s / exp(w[17] * w[18]))
            else s * (1 + exp(w[8]) * (11 - old.difficulty) * s.pow(-w[9]) * (exp((1 - r) * w[10]) - 1) *
                (if (g == 2) w[15] else 1.0) * (if (g == 4) w[16] else 1.0))
        }
        return finish(stability, difficulty, now, old.reps + 1, old.lapses + if (g == 1) 1 else 0, g)
    }

    private fun finish(s: Double, d: Double, now: Double, reps: Int, lapses: Int, g: Int): Recall {
        val stability = s.coerceIn(0.001, 36500.0)
        // A missed card comes back in the same session.
        return Recall(stability, d, now, if (g == 1) now else now + interval(stability), reps, lapses)
    }
}
