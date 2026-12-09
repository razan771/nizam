package com.nizam.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.nizam.app.core.theme.NizamTheme
import com.nizam.app.notification.NizamDeepLinks
import com.nizam.app.ui.navigation.NizamNavHost
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : ComponentActivity() {

    private val pendingDeepLinkRoute = MutableStateFlow<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIntent(intent)

        val container = (application as NizamApplication).container
        setContent {
            NizamTheme {
                val deepLink by pendingDeepLinkRoute.collectAsState()
                NizamNavHost(
                    container = container,
                    pendingDeepLinkRoute = deepLink,
                    onDeepLinkConsumed = { pendingDeepLinkRoute.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        val route = NizamDeepLinks.parseDestinationRoute(intent?.data)
        if (route != null) {
            pendingDeepLinkRoute.value = route
        }
    }
}
