package com.example.di

import android.content.Context
import com.example.data.local.FitTrackDatabase
import com.example.data.repository.FitTrackRepository

class AppContainer(context: Context) {
    val database: FitTrackDatabase by lazy {
        FitTrackDatabase.getInstance(context)
    }

    val repository: FitTrackRepository by lazy {
        FitTrackRepository(
            foodDao = database.foodDao(),
            waterDao = database.waterDao(),
            workoutDao = database.workoutDao(),
            profileDao = database.profileDao()
        )
    }
}
