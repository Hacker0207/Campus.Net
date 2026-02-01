package com.example.campusnet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.example.campusnet.data.AuthRepository
import com.example.campusnet.data.NotesRepository
import com.example.campusnet.data.ProblemsRepository
import com.example.campusnet.data.UserRepository
import com.example.campusnet.ui.navigation.AppNavigation
import com.example.campusnet.ui.theme.CampusNetTheme

@Composable
fun CampusNetApp(
    authRepository: AuthRepository,
    userRepository: UserRepository
) {
    val notesRepository = remember { NotesRepository() }
    val problemsRepository = remember { ProblemsRepository() }
    CampusNetTheme {
        AppNavigation(
            authRepository = authRepository,
            userRepository = userRepository,
            notesRepository = notesRepository,
            problemsRepository = problemsRepository
        )
    }
}
