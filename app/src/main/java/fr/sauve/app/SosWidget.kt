package fr.sauve.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.RemoteViews
import fr.sauve.app.engine.EmergencyDirectory
import fr.sauve.app.i18n.isFrench
import fr.sauve.app.i18n.systemCountryCode

/**
 * Widget SOS : deux gestes vitaux ouverts directement et le numéro d'urgence
 * résolu depuis le pays choisi (ou le code région système, sinon repli 112 UE).
 */
class SosWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val savedIso = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(KEY_COUNTRY, null)
        val number = EmergencyDirectory.resolve(savedIso, systemCountryCode()).primaryMedical
        val callLabel = if (isFrench()) "Appeler le $number" else "Call $number"

        val views = RemoteViews(context.packageName, R.layout.widget_sos).apply {
            setOnClickPendingIntent(R.id.widget_cardiac, openScreen(context, Screen.CARDIAC, 1))
            setOnClickPendingIntent(R.id.widget_choking, openScreen(context, Screen.CHOKING, 2))
            setTextViewText(R.id.widget_call, callLabel)
            val dial = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
            setOnClickPendingIntent(R.id.widget_call, PendingIntent.getActivity(context, 3, dial, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))
            setOnClickPendingIntent(R.id.widget_root, openScreen(context, Screen.HOME, 0))
        }
        appWidgetIds.forEach { appWidgetManager.updateAppWidget(it, views) }
    }

    private fun openScreen(context: Context, screen: Screen, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
            .putExtra(Screen.EXTRA, screen.name)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        return PendingIntent.getActivity(context, requestCode, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    companion object {
        private const val PREFS_NAME = "sauve"
        private const val KEY_COUNTRY = "emergency_country"
    }
}
