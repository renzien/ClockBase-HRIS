package com.renzien.clockbase

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import com.renzien.clockbase.ui.navigation.ClockBaseNavGraph
import com.renzien.clockbase.ui.theme.ClockBaseTheme

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ClockBaseTheme {
                ClockBaseNavGraph()
            }
        }
    }
}