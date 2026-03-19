package com.example.manhattanlandmarklens.ar

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

object LocationUtils {
    private const val LOCATION_PERMISSION_CODE = 1
    private const val LOCATION_PERMISSION = Manifest.permission.ACCESS_FINE_LOCATION

    fun hasLocationPermission(activity: Activity): Boolean {
        return ContextCompat.checkSelfPermission(activity, LOCATION_PERMISSION) ==
                PackageManager.PERMISSION_GRANTED
    }

    fun requestLocationPermission(activity: Activity) {
        ActivityCompat.requestPermissions(
            activity, arrayOf(LOCATION_PERMISSION), LOCATION_PERMISSION_CODE
        )
    }

    fun shouldShowRequestPermissionRationale(activity: Activity): Boolean {
        return ActivityCompat.shouldShowRequestPermissionRationale(activity, LOCATION_PERMISSION)
    }
}
