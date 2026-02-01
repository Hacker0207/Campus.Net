package com.example.campusnet

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.campusnet.data.AuthRepositoryImpl
import com.example.campusnet.data.CampusUser
import com.example.campusnet.data.UserRepository
import com.example.campusnet.ui.screens.SplashScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@SuppressLint("CustomSplashScreen")
class SplashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val authRepository = AuthRepositoryImpl()
            val userRepository = UserRepository()
            var user by remember { mutableStateOf<CampusUser?>(null) }
            var isLoggedIn by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                isLoggedIn = authRepository.currentUser != null
                if (isLoggedIn) {
                    user = withContext(Dispatchers.IO) {
                        authRepository.currentUser?.uid?.let { userRepository.getCurrentUser(it) }
                    }
                }
            }

            SplashScreen(
                onNavigateToLogin = {
                    startActivity(Intent(this, MainActivity::class.java).apply {
                        putExtra("route", "login")
                    })
                    finish()
                },
                onNavigateToPendingApproval = {
                    startActivity(Intent(this, MainActivity::class.java).apply {
                        putExtra("route", "pending_approval")
                    })
                    finish()
                },
                onNavigateToStudentDashboard = {
                    startActivity(Intent(this, MainActivity::class.java).apply {
                        putExtra("route", "student_dashboard")
                    })
                    finish()
                },
                onNavigateToFacultyDashboard = {
                    startActivity(Intent(this, MainActivity::class.java).apply {
                        putExtra("route", "faculty_dashboard")
                    })
                    finish()
                },
                onNavigateToAdminDashboard = {
                    startActivity(Intent(this, MainActivity::class.java).apply {
                        putExtra("route", "admin_dashboard")
                    })
                    finish()
                },
                isLoggedIn = isLoggedIn,
                userApproved = user?.isApproved,
                userRole = user?.role?.name
            )
        }
    }
}
