package com.leon.masakin.util

import android.content.Context
import com.leon.masakin.AppContainer
import com.leon.masakin.MasakinApp

val Context.appContainer: AppContainer
    get() = (applicationContext as MasakinApp).container
