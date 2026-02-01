package com.example.campusnet

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.remember
import com.example.campusnet.data.AuthRepositoryImpl
import com.example.campusnet.data.UserRepository

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val authRepository = remember { AuthRepositoryImpl() }
            val userRepository = remember { UserRepository() }
            CampusNetApp(
                authRepository = authRepository,
                userRepository = userRepository
            )
        }
    }
}
