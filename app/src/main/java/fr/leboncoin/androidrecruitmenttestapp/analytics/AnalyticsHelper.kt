package fr.leboncoin.androidrecruitmenttestapp.analytics

import android.content.Context
import android.util.Log
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AnalyticsHelper @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {


    fun trackSelection(itemId: String) {
        context.getSharedPreferences(ANALYTICS_SHARED_PREFS, Context.MODE_PRIVATE)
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
