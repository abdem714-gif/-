package com.samil.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.samil.app.screens.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    val nav = rememberNavController()
                    val authVm: AuthViewModel = viewModel()
                    val adVm: AdViewModel = viewModel()

                    NavHost(nav, startDestination = "phone") {
                        composable("phone") { PhoneLoginScreen(authVm) { nav.navigate("otp") } }
                        composable("otp") {
                            OtpScreen(authVm) {
                                nav.navigate("home") { popUpTo("phone") { inclusive = true } }
                            }
                        }
                        composable("home") {
                            HomeScreen(
                                adVm,
                                onCategory = { cat -> nav.navigate("category/$cat") },
                                onAdd = { nav.navigate("add") }
                            )
                        }
                        composable("category/{name}") { back ->
                            val name = back.arguments?.getString("name") ?: ""
                            CategoryScreen(adVm, name) { adId -> nav.navigate("ad/$adId") }
                        }
                        composable("ad/{id}") { back ->
                            val id = back.arguments?.getString("id") ?: ""
                            AdDetailScreen(adVm, id) { nav.popBackStack() }
                        }
                        composable("add") { AddAdScreen(adVm) { nav.popBackStack() } }
                    }
                }
            }
        }
    }
}
