package fr.leboncoin.androidrecruitmenttestapp.utils

import android.content.Context
import android.util.Log
import androidx.core.content.edit

class AnalyticsHelper(context: Context) {

    // The helper outlives activities: keeping one of them here would leak it.
    private val applicationContext = context.applicationContext

    fun trackSelection(itemId: String) {
        applicationContext.getSharedPreferences(ANALYTICS_SHARED_PREFS, Context.MODE_PRIVATE)
            .edit { putString(SELECTED_ITEM_KEY, itemId) }

        Log.d(TAG, "User selected item - $itemId")
    }

    fun trackScreenView(screenName: String) {
        Log.d(TAG, "Screen viewed - $screenName")
    }

    private companion object {
        const val TAG = "Analytics"
        const val ANALYTICS_SHARED_PREFS = "analytics_prefs"
        const val SELECTED_ITEM_KEY = "selected_item"
    }
}
