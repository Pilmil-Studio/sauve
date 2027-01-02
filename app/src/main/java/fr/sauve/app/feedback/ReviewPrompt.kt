package fr.sauve.app.feedback

import android.content.Context
import java.time.LocalDate

/**
 * Règle de déclenchement de l'invite d'avis Play Store.
 * Ne doit jamais s'afficher en situation d'urgence ([inEmergency] == true).
 */
object ReviewPrompt {
    const val MIN_DAYS = 5

    fun nextCount(count: Int, last: Long, today: Long): Int =
        if (today > last && count < MIN_DAYS) count + 1 else count

    fun eligible(
        days: Int,
        calmPracticeCompleted: Boolean,
        done: Boolean,
        play: Boolean,
        inEmergency: Boolean,
    ): Boolean = play && calmPracticeCompleted && days >= MIN_DAYS && !done && !inEmergency

    fun prefs(context: Context) = context.getSharedPreferences("review", Context.MODE_PRIVATE)

    @Suppress("DEPRECATION")
    private fun fromPlay(context: Context): Boolean =
        context.packageManager.getInstallerPackageName(context.packageName) == "com.android.vending"

    fun visit(context: Context) {
        if (!fromPlay(context)) return
        val data = prefs(context)
        val today = LocalDate.now().toEpochDay()
        val count = data.getInt("days", 0)
        val next = nextCount(count, data.getLong("last", Long.MIN_VALUE), today)
        if (next != count) data.edit().putInt("days", next).putLong("last", today).apply()
    }

    fun calmPracticeCompleted(context: Context) {
        if (fromPlay(context)) prefs(context).edit().putBoolean("calm_practice", true).apply()
    }

    fun pending(context: Context, inEmergency: Boolean): Boolean {
        val data = prefs(context)
        return eligible(
            days = data.getInt("days", 0),
            calmPracticeCompleted = data.getBoolean("calm_practice", false),
            done = data.getBoolean("done", false),
            play = fromPlay(context),
            inEmergency = inEmergency,
        )
    }

    fun finish(context: Context) {
        prefs(context).edit().putBoolean("done", true).remove("calm_practice").apply()
    }
}
