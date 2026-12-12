package com.accidentguard.hospital

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.accidentguard.hospital.theme.HospitalModuleTheme
import com.accidentguard.hospital.ui.navigation.HospitalNavGraph

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HospitalModuleTheme {
                HospitalNavGraph()
            }
        }
    }
}
