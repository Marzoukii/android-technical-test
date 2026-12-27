package fr.leboncoin.androidrecruitmenttestapp.di

import android.content.Context
import fr.leboncoin.androidrecruitmenttestapp.utils.AnalyticsHelper
import fr.leboncoin.data.di.DataDependencies


interface AppDependenciesProvider {
    val dependencies: AppDependencies
}

class AppDependencies(context: Context) {
    val analyticsHelper: AnalyticsHelper by lazy { AnalyticsHelper(context) }
    val dataDependencies: DataDependencies by lazy { DataDependencies() }
}
