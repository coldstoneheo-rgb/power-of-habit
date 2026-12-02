package com.example.powerofhabit.update

import android.app.Activity
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory

/** 릴리스: 진짜 Play 관리자. */
object AppUpdateManagers {
  fun create(activity: Activity): AppUpdateManager = AppUpdateManagerFactory.create(activity.applicationContext)
}
