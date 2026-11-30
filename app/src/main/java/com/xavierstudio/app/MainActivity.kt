package com.xavierstudio.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.xavierstudio.app.features.Category
import com.xavierstudio.app.features.features
import com.xavierstudio.app.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { XavierTheme { AppNav() } }
    }
}

@Composable
private fun AppNav() {
    val nav = rememberNavController()
    NavHost(nav, startDestination = "home") {
        composable("home") {
            HomeScreen(onCategory = { nav.navigate("cat/${it.id}") }, onSettings = { nav.navigate("settings") })
        }
        composable("cat/{id}") { e ->
            val c = Category.entries.firstOrNull { it.id == e.arguments?.getString("id") }
            if (c != null) CategoryScreen(c, { nav.popBackStack() }) { nav.navigate("tool/${it.id}") }
        }
        composable("tool/{id}") { e ->
            val f = features.firstOrNull { it.id == e.arguments?.getString("id") }
            if (f != null) ToolScreen(f) { nav.popBackStack() }
        }
        composable("settings") { SettingsScreen { nav.popBackStack() } }
    }
}
