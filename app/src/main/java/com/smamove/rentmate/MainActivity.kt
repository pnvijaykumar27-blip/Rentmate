package com.smamove.rentmate

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import com.smamove.rentmate.data.local.SettingsDataStore
import com.smamove.rentmate.navigation.AppNavigation
import com.smamove.rentmate.repository.AuthRepository
import com.smamove.rentmate.ui.theme.RentMateTheme

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AuthRepository.initSession(applicationContext)
        enableEdgeToEdge()

        val settingsDataStore = SettingsDataStore.getInstance(applicationContext)

        setContent {
            val isDarkMode by settingsDataStore.isDarkMode.collectAsState(initial = false)

            RentMateTheme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}
