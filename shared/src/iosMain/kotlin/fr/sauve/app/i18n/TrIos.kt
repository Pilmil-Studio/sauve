package fr.sauve.app.i18n

import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.NSLocaleCountryCode
import platform.Foundation.currentLocale
import platform.Foundation.preferredLanguages
import platform.Foundation.timeIntervalSince1970

/** Première langue préférée de l'iPhone (« fr-FR » donne « fr »). */
actual fun systemLanguage(): String =
    (NSLocale.preferredLanguages.firstOrNull() as? String)?.substringBefore("-") ?: "en"

/** Code région des réglages iOS (ex. « FR », « CH »), sans permission de localisation. */
actual fun systemCountryCode(): String? =
    (NSLocale.currentLocale.objectForKey(NSLocaleCountryCode) as? String)?.uppercase()?.takeIf { it.length == 2 }

actual fun currentTimeHHmm(): String {
    val formatter = NSDateFormatter()
    // Locale fixe : toujours sur 24 h, même si l'iPhone affiche l'heure sur 12 h.
    formatter.locale = NSLocale(localeIdentifier = "en_US_POSIX")
    formatter.dateFormat = "HH:mm"
    return formatter.stringFromDate(NSDate())
}

actual fun currentTimeMillis(): Long = (NSDate().timeIntervalSince1970 * 1000).toLong()
