package com.example.meteodenik

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.meteodenik.ui.DetailObrazovka
import com.example.meteodenik.ui.theme.MeteoDenikTheme

private const val TAG = "Cyklus"

class DetailMestaActivity : ComponentActivity() {

    companion object {
        const val EXTRA_MESTO = "com.example.meteodenik.extra.MESTO"
        const val EXTRA_TEPLOTA = "com.example.meteodenik.extra.TEPLOTA"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "DetailMestaActivity  onCreate   (savedInstanceState = $savedInstanceState)")

        val mesto = intent.getStringExtra(EXTRA_MESTO) ?: getString(R.string.mesto_nezname)
        val teplota = intent.getDoubleExtra(EXTRA_TEPLOTA, Double.NaN)

        enableEdgeToEdge()
        setContent {
            MeteoDenikTheme {
                DetailObrazovka(mesto = mesto, teplota = teplota)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "DetailMestaActivity  onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "DetailMestaActivity  onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "DetailMestaActivity  onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "DetailMestaActivity  onStop")
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(TAG, "DetailMestaActivity  onRestart")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "DetailMestaActivity  onDestroy  (isFinishing = $isFinishing)")
    }
}
