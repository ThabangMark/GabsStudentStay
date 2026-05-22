package com.gabsstudentstay

import androidx.multidex.MultiDexApplication
import com.google.firebase.FirebaseApp

class GabsApp : MultiDexApplication() {   // change Application → MultiDexApplication
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
    }
}