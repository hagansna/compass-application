package com.hagansna.compass

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

/**
 * Main activity for the Compass application.
 * Displays a compass with cardinal directions, bearing, GPS coordinates, and altitude.
 */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // TODO: Set content view once layout is created
        // setContentView(R.layout.activity_main)
    }

    override fun onResume() {
        super.onResume()
        // TODO: Register sensor listeners
    }

    override fun onPause() {
        super.onPause()
        // TODO: Unregister sensor listeners
    }
}
