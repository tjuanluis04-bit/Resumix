package com.resumix.app

import android.app.Application
import com.resumix.app.data.AppDatabase

class ResumixApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.obtener(this) }
}
