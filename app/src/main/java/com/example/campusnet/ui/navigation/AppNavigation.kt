package com.example.campusnet.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.campusnet.data.AuthRepository
import com.example.campusnet.data.NotesRepository
import com.example.campusnet.data.ProblemsRepository
import com.example.campusnet.data.UserRepository
import com.example.campusnet.ui.screens.LoginScreen
import com.example.campusnet.ui.screens.PendingApprovalScreen
import com.example.campusnet.ui.screens.SplashScreen
import com.example.campusnet.ui.screens.admin.AdminDashboard
import com.example.campusnet.ui.screens.faculty.FacultyDashboard
import com.example.campusnet.ui.screens.student.StudentDashboard

@Composable
fun AppNavigation(
    authRepository: AuthRepository,
    userRepository: UserRepository,
    notesRepository: NotesRepository,
    problemsRepository: ProblemsRepository
) {
    val navController = rememberNavController()
    val vm: AppViewModel = viewModel(
        factory = AppViewModelFactory(authRepository, userRepository, notesRepository, problemsRepository)
    )
    val authState by vm.authState.collectAsState()
    val currentUser by vm.currentUser.collectAsState()
    val pendingUsers by vm.pendingUsers.collectAsState(initial = emptyList())
    val approvedNotes by vm.approvedNotes.collectAsState(initial = emptyList())
    val myProblems by vm.myProblems.collectAsState(initial = emptyList())
    val pendingNotes by vm.pendingNotes.collectAsState(initial = emptyList())

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = vm.snackbarHostState) }
    ) { _ ->
        NavHost(
            navController = navController,
            startDestination = NavRoutes.SPLASH
        ) {
            composable(NavRoutes.SPLASH) {
                SplashScreen(
                    onNavigateToLogin = {
                        navController.navigate(NavRoutes.LOGIN) { popUpTo(NavRoutes.SPLASH) { inclusive = true } }
                    },
                    onNavigateToPendingApproval = {
                        navController.navigate(NavRoutes.PENDING_APPROVAL) { popUpTo(NavRoutes.SPLASH) { inclusive = true } }
                    },
                    onNavigateToStudentDashboard = {
                        navController.navigate(NavRoutes.STUDENT_DASHBOARD) { popUpTo(NavRoutes.SPLASH) { inclusive = true } }
                    },
                    onNavigateToFacultyDashboard = {
                        navController.navigate(NavRoutes.FACULTY_DASHBOARD) { popUpTo(NavRoutes.SPLASH) { inclusive = true } }
                    },
                    onNavigateToAdminDashboard = {
                        navController.navigate(NavRoutes.ADMIN_DASHBOARD) { popUpTo(NavRoutes.SPLASH) { inclusive = true } }
                    },
                    isLoggedIn = authState != null,
                    userApproved = currentUser?.isApproved,
                    userRole = currentUser?.role?.name
                )
            }
            composable(NavRoutes.LOGIN) {
                LoginScreen(
                    authRepository = authRepository,
                    snackbarHostState = vm.snackbarHostState,
                    onLoginSuccess = { }
                )
            }
            composable(NavRoutes.PENDING_APPROVAL) {
                PendingApprovalScreen(
                    user = currentUser,
                    onSignOut = {
                        authRepository.signOut()
                        navController.navigate(NavRoutes.LOGIN) { popUpTo(0) { inclusive = true } }
                    },
                    onApproved = { role ->
                        when (role) {
                            "STUDENT" -> navController.navigate(NavRoutes.STUDENT_DASHBOARD) { popUpTo(NavRoutes.PENDING_APPROVAL) { inclusive = true } }
                            "FACULTY" -> navController.navigate(NavRoutes.FACULTY_DASHBOARD) { popUpTo(NavRoutes.PENDING_APPROVAL) { inclusive = true } }
                            "ADMIN" -> navController.navigate(NavRoutes.ADMIN_DASHBOARD) { popUpTo(NavRoutes.PENDING_APPROVAL) { inclusive = true } }
                            else -> navController.navigate(NavRoutes.STUDENT_DASHBOARD) { popUpTo(NavRoutes.PENDING_APPROVAL) { inclusive = true } }
                        }
                    }
                )
            }
            composable(NavRoutes.STUDENT_DASHBOARD) {
                StudentDashboard(
                    approvedNotes = approvedNotes,
                    myProblems = myProblems,
                    onUploadNote = { /* TODO: open upload dialog */ },
                    onSubmitProblem = { /* TODO: open problem dialog */ },
                    onCampusMap = { /* TODO: open map */ },
                    onSignOut = {
                        authRepository.signOut()
                        navController.navigate(NavRoutes.LOGIN) { popUpTo(0) { inclusive = true } }
                    }
                )
            }
            composable(NavRoutes.FACULTY_DASHBOARD) {
                FacultyDashboard(
                    pendingNotes = pendingNotes,
                    onAcceptNote = { vm.acceptNote(it) },
                    onRejectNote = { vm.rejectNote(it) },
                    onOpenChat = { /* TODO */ },
                    onSignOut = {
                        authRepository.signOut()
                        navController.navigate(NavRoutes.LOGIN) { popUpTo(0) { inclusive = true } }
                    }
                )
            }
            composable(NavRoutes.ADMIN_DASHBOARD) {
                AdminDashboard(
                    pendingUsers = pendingUsers,
                    onApproveUser = { vm.approveUser(it) },
                    onRejectUser = { vm.rejectUser(it) },
                    onNoteModeration = { /* TODO */ },
                    onCampusMapManagement = { /* TODO */ },
                    onSignOut = {
                        authRepository.signOut()
                        navController.navigate(NavRoutes.LOGIN) { popUpTo(0) { inclusive = true } }
                    }
                )
            }
        }
    }

    LaunchedEffect(currentUser) {
        if (navController.currentDestination?.route == NavRoutes.LOGIN && currentUser != null) {
            if (currentUser?.isApproved == true) {
                val route = when (currentUser?.role?.name) {
                    "STUDENT" -> NavRoutes.STUDENT_DASHBOARD
                    "FACULTY" -> NavRoutes.FACULTY_DASHBOARD
                    "ADMIN" -> NavRoutes.ADMIN_DASHBOARD
                    else -> NavRoutes.PENDING_APPROVAL
                }
                navController.navigate(route) { popUpTo(NavRoutes.LOGIN) { inclusive = true } }
            } else {
                navController.navigate(NavRoutes.PENDING_APPROVAL) { popUpTo(NavRoutes.LOGIN) { inclusive = true } }
            }
        }
    }
}
