package com.fitnessrpg

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.fitnessrpg.data.LocalProgressStore
import java.time.LocalDate

class WorkoutStreakWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val store = LocalProgressStore(context)
        val language = AppLanguage.fromCode(store.loadLanguage())
        val today = LocalDate.now().toString()
        val done = store.loadWorkoutCompletedToday(today)
        ids.forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.widget_workout_streak)
            views.setTextViewText(R.id.widget_title, if (language == AppLanguage.SPANISH) "FITNESS RPG" else "FITNESS RPG")
            views.setTextViewText(R.id.widget_streak_label, if (language == AppLanguage.SPANISH) "RACHA" else "STREAK")
            views.setTextViewText(R.id.widget_streak, "🔥 ${store.loadStreak()}")
            views.setTextViewText(R.id.widget_status, if (done) {
                if (language == AppLanguage.SPANISH) "Entrenamiento completado ✓" else "Workout completed ✓"
            } else {
                if (language == AppLanguage.SPANISH) "Tu entrenamiento te espera" else "Your workout is waiting"
            })
            val intent = Intent(context, MainActivity::class.java)
            val pending = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widget_root, pending)
            manager.updateAppWidget(id, views)
        }
    }

    companion object {
        fun refresh(context: Context) {
            val intent = Intent(context, WorkoutStreakWidget::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS,
                    AppWidgetManager.getInstance(context).getAppWidgetIds(
                        android.content.ComponentName(context, WorkoutStreakWidget::class.java)))
            }
            context.sendBroadcast(intent)
        }
    }
}