package fr.sauve.app.i18n

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

actual fun systemLanguage(): String = Locale.getDefault().language

actual fun systemCountryCode(): String? = Locale.getDefault().country.uppercase().takeIf { it.length == 2 }

actual fun currentTimeHHmm(): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

actual fun currentTimeMillis(): Long = System.currentTimeMillis()
