package fr.sauve.app.engine

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import fr.sauve.app.i18n.minutesSeconds
import fr.sauve.app.i18n.tr

enum class CprEventKind {
    CPR_STARTED,
    CALL_PLACED,
    RELAY_2MIN,
    AED_PADS_PLACED,
    AED_SHOCK_DELIVERED,
    AED_NO_SHOCK,
    CPR_RESUMED,
    CPR_PAUSED,
}

data class CprTimelineEvent(
    val kind: CprEventKind,
    val timeHHmm: String,
    val elapsedSeconds: Long,
    val shockNumber: Int? = null,
)

/**
 * Journal horodaté automatique de l'intervention RCP / DAE, conçu pour être lu
 * d'un coup d'œil lors de la transmission au SAMU / 15 / 112.
 */
class CprTimelineSession(initialEvents: List<CprTimelineEvent> = emptyList()) {
    private val _events = mutableStateListOf<CprTimelineEvent>().apply { addAll(initialEvents) }
    val events: List<CprTimelineEvent> get() = _events.toList()

    var aedPadsPlaced by mutableStateOf(initialEvents.any { it.kind == CprEventKind.AED_PADS_PLACED })
        private set

    var shockCount by mutableStateOf(initialEvents.count { it.kind == CprEventKind.AED_SHOCK_DELIVERED })
        private set

    var startedAtTime by mutableStateOf(initialEvents.firstOrNull { it.kind == CprEventKind.CPR_STARTED }?.timeHHmm)
        private set

    var aedPlacedAtTime by mutableStateOf(initialEvents.firstOrNull { it.kind == CprEventKind.AED_PADS_PLACED }?.timeHHmm)
        private set

    fun recordCprStartOrResume(timeHHmm: String, elapsedSeconds: Long) {
        if (startedAtTime == null) {
            startedAtTime = timeHHmm
            append(CprEventKind.CPR_STARTED, timeHHmm, elapsedSeconds)
        } else {
            append(CprEventKind.CPR_RESUMED, timeHHmm, elapsedSeconds)
        }
    }

    fun recordCprPaused(timeHHmm: String, elapsedSeconds: Long) {
        if (startedAtTime != null) {
            append(CprEventKind.CPR_PAUSED, timeHHmm, elapsedSeconds)
        }
    }

    fun recordCallPlaced(timeHHmm: String, elapsedSeconds: Long) {
        append(CprEventKind.CALL_PLACED, timeHHmm, elapsedSeconds)
    }

    fun recordRelay(timeHHmm: String, elapsedSeconds: Long) {
        append(CprEventKind.RELAY_2MIN, timeHHmm, elapsedSeconds)
    }

    fun recordAedPadsPlaced(timeHHmm: String, elapsedSeconds: Long) {
        if (!aedPadsPlaced) {
            aedPadsPlaced = true
            aedPlacedAtTime = timeHHmm
            append(CprEventKind.AED_PADS_PLACED, timeHHmm, elapsedSeconds)
        }
    }

    fun recordAedShock(timeHHmm: String, elapsedSeconds: Long): Int {
        if (!aedPadsPlaced) {
            recordAedPadsPlaced(timeHHmm, elapsedSeconds)
        }
        shockCount += 1
        append(CprEventKind.AED_SHOCK_DELIVERED, timeHHmm, elapsedSeconds, shockNumber = shockCount)
        return shockCount
    }

    fun recordAedNoShock(timeHHmm: String, elapsedSeconds: Long) {
        if (!aedPadsPlaced) {
            recordAedPadsPlaced(timeHHmm, elapsedSeconds)
        }
        append(CprEventKind.AED_NO_SHOCK, timeHHmm, elapsedSeconds)
    }

    fun clear() {
        _events.clear()
        aedPadsPlaced = false
        shockCount = 0
        startedAtTime = null
        aedPlacedAtTime = null
    }

    /** Résumé sur une ligne à dicter rapidement au médecin régulateur (ex. « Début RCP 14:32 · DAE posé 14:35 · Choc 1 · 04:10 »). */
    fun handoverSummary(elapsedSeconds: Long): String {
        val parts = mutableListOf<String>()
        startedAtTime?.let { parts += tr("Début RCP $it", "CPR start $it") }
        aedPlacedAtTime?.let { parts += tr("DAE posé $it", "AED on $it") }
        if (shockCount > 0) {
            parts += if (shockCount == 1) {
                tr("1 choc", "1 shock")
            } else {
                tr("$shockCount chocs", "$shockCount shocks")
            }
        }
        if (elapsedSeconds > 0L) {
            parts += minutesSeconds(elapsedSeconds)
        }
        return if (parts.isEmpty()) {
            tr("Aucun événement horodaté", "No timed event yet")
        } else {
            parts.joinToString(" · ")
        }
    }

    fun serialize(): String = _events.joinToString(RECORD_SEP) { e ->
        listOf(e.kind.name, e.timeHHmm.replace(FIELD_SEP, "-"), e.elapsedSeconds.toString(), e.shockNumber?.toString().orEmpty())
            .joinToString(FIELD_SEP)
    }

    fun restoreFrom(raw: String?) {
        clear()
        val parsed = deserialize(raw)
        _events.addAll(parsed)
        aedPadsPlaced = parsed.any { it.kind == CprEventKind.AED_PADS_PLACED }
        shockCount = parsed.count { it.kind == CprEventKind.AED_SHOCK_DELIVERED }
        startedAtTime = parsed.firstOrNull { it.kind == CprEventKind.CPR_STARTED }?.timeHHmm
        aedPlacedAtTime = parsed.firstOrNull { it.kind == CprEventKind.AED_PADS_PLACED }?.timeHHmm
    }

    private fun append(kind: CprEventKind, timeHHmm: String, elapsedSeconds: Long, shockNumber: Int? = null) {
        _events.add(CprTimelineEvent(kind, timeHHmm, elapsedSeconds.coerceAtLeast(0L), shockNumber))
    }

    companion object {
        private const val RECORD_SEP = ";"
        private const val FIELD_SEP = "|"

        fun formatEventLabel(event: CprTimelineEvent): String = when (event.kind) {
            CprEventKind.CPR_STARTED -> tr("Début RCP", "CPR started")
            CprEventKind.CALL_PLACED -> tr("Appel secours", "Emergency call")
            CprEventKind.RELAY_2MIN -> tr("Relais 2 min", "2-min swap")
            CprEventKind.AED_PADS_PLACED -> tr("DAE posé", "AED pads placed")
            CprEventKind.AED_SHOCK_DELIVERED -> tr("Choc ${event.shockNumber ?: 1}", "Shock ${event.shockNumber ?: 1}")
            CprEventKind.AED_NO_SHOCK -> tr("Aucun choc indiqué", "No shock advised")
            CprEventKind.CPR_RESUMED -> tr("Reprise RCP", "CPR resumed")
            CprEventKind.CPR_PAUSED -> tr("Pause RCP", "CPR paused")
        }

        fun deserialize(raw: String?): List<CprTimelineEvent> {
            if (raw.isNullOrBlank()) return emptyList()
            return raw.split(RECORD_SEP).mapNotNull { chunk ->
                val fields = chunk.split(FIELD_SEP)
                if (fields.size < 3) return@mapNotNull null
                val kind = CprEventKind.entries.firstOrNull { it.name == fields[0] } ?: return@mapNotNull null
                val time = fields[1].ifBlank { return@mapNotNull null }
                val elapsed = fields[2].toLongOrNull()?.coerceAtLeast(0L) ?: 0L
                val shockNum = fields.getOrNull(3)?.toIntOrNull()
                CprTimelineEvent(kind, time, elapsed, shockNum)
            }
        }
    }
}
