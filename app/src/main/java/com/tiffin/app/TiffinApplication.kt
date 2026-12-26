package com.tiffin.app

import android.app.Application
import com.tiffin.app.di.AppContainer

class TiffinApplication : Application() {
    val container by lazy { AppContainer(this) }
}
