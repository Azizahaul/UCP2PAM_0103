package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.local.SessionManager
import com.example.ternakku.navigation.AppNavigation
import com.example.ternakku.remote.RetrofitClient
import com.example.ternakku.repository.AuthRepository
import com.example.ternakku.repository.HewanRepository
import com.example.ternakku.ui.theme.TernakKUTheme
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.AuthViewModelFactory
import com.example.ternakku.viewmodel.HewanViewModel
import com.example.ternakku.viewmodel.HewanViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val sessionManager = SessionManager(applicationContext)
        val apiService = RetrofitClient.createApiService(sessionManager)
        val authRepository = AuthRepository(apiService, sessionManager)
        val hewanRepository = HewanRepository(apiService)

        setContent {
            TernakKUTheme {
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModelFactory(authRepository)
                )
                val hewanViewModel: HewanViewModel = viewModel(
                    factory = HewanViewModelFactory(hewanRepository)
                )

                AppNavigation(
                    authViewModel = authViewModel,
                    hewanViewModel = hewanViewModel
                )
            }
        }
    }
}