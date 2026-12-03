package fr.sauve.app.engine

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Hémorragie en cours : le chrono de compression et l'heure du garrot survivent quand on quitte l'écran. */
class BleedingSession(
    startedAtMillis: Long? = null,
    startedAtTime: String? = null,
    tourniquetTime: String? = null,
) {
    /** Heure murale du début de la compression. */
    var startedAtMillis by mutableStateOf(startedAtMillis)
        private set

    /** La même, en « HH:mm », pour reconnaître une ancienne session. */
    var startedAtTime by mutableStateOf(startedAtTime)
        private set

    var tourniquetTime by mutableStateOf(tourniquetTime)

    /** Sans effet si la compression a déjà commencé. */
    fun start(nowMillis: Long, nowTime: String) {
        if (startedAtMillis != null) return
        startedAtMillis = nowMillis
        startedAtTime = nowTime
    }

    fun elapsedSeconds(nowMillis: Long): Long {
        val start = startedAtMillis ?: return 0L
        return ((nowMillis - start) / 1000L).coerceAtLeast(0L)
    }

    fun clear() {
        startedAtMillis = null
        startedAtTime = null
        tourniquetTime = null
    }
}
