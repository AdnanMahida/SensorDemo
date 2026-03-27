package com.ad.sensordemo.core

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.ad.sensordemo.utility.helper.NetworkConnectionLiveData
import dagger.hilt.android.AndroidEntryPoint

/**
 * Base Activity class is parent of all other activities
 * This class contains all the common functions of child activities
 */

@AndroidEntryPoint
abstract class BaseActivity : AppCompatActivity() {

    var isNetworkConnected: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setUpInsetsColor()
        monitorNetworkConnection()
        attachObserver()
    }

    //setting only ligt theme
    private fun setUpInsetsColor() {
        val insetsController = WindowCompat.getInsetsController(
            window, window.decorView
        )
        insetsController.isAppearanceLightNavigationBars = true
        insetsController.isAppearanceLightStatusBars = true
    }

    /**
     * Used for monitor observers with live data or flow
     * */
    private fun monitorNetworkConnection() {
        val networkConnectionLiveData = NetworkConnectionLiveData(applicationContext)
        networkConnectionLiveData.observe(this@BaseActivity) { isConnected ->
            // monitor app connection 'isConnected'
            isNetworkConnected = isConnected
            if (isConnected) {
                // internet available
            } else {
                Toast.makeText(
                    this,
                    "Internet is not available, APIs call may be stopped",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }


    open fun attachObserver() {}


}