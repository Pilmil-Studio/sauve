package fr.sauve.app.engine

/**
 * Consignes demandées avant que la synthèse vocale soit prête (démarrage à froid depuis le widget ou un raccourci).
 * Gardées dans l'ordre, jouées à l'ouverture du moteur, effacées par [clear] dès que la voix est coupée ou l'écran quitté.
 */
class PendingSpeech(private val maxSize: Int = MAX_PENDING) {
    private val queue = ArrayList<String>()

    /** Comme `speak` : [flush] remplace ce qui attendait, sinon la consigne s'ajoute à la suite. */
    fun add(text: String, flush: Boolean) {
        if (flush) queue.clear()
        queue.add(text)
        while (queue.size > maxSize) queue.removeAt(0)
    }

    fun clear() = queue.clear()

    /** Rend les consignes à jouer dans l'ordre et vide l'attente. */
    fun drain(): List<String> = queue.toList().also { queue.clear() }

    private companion object {
        const val MAX_PENDING = 3
    }
}
