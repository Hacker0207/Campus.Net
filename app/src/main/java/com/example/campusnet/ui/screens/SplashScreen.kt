package com.example.campusnet.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.*
import com.example.campusnet.R
import com.example.campusnet.ui.theme.CampusNetTheme
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToPendingApproval: () -> Unit,
    onNavigateToStudentDashboard: () -> Unit,
    onNavigateToFacultyDashboard: () -> Unit,
    onNavigateToAdminDashboard: () -> Unit,
    isLoggedIn: Boolean,
    userApproved: Boolean?,
    userRole: String?
) {
    var startAnimation by remember { mutableStateOf(false) }

    val logoAlpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(800),
        label = "logo_alpha"
    )

    val textOffsetY by animateDpAsState(
        targetValue = if (startAnimation) 0.dp else 24.dp,
        animationSpec = tween(700, delayMillis = 200),
        label = "text_slide"
    )

    val textAlpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(700, delayMillis = 200),
        label = "text_alpha"
    )

    LaunchedEffect(Unit) {
        startAnimation = true
        delay(2800)
        when {
            !isLoggedIn -> onNavigateToLogin()
            userApproved != true -> onNavigateToPendingApproval()
            userRole == "STUDENT" -> onNavigateToStudentDashboard()
            userRole == "FACULTY" -> onNavigateToFacultyDashboard()
            userRole == "ADMIN" -> onNavigateToAdminDashboard()
            else -> onNavigateToLogin()
        }
    }

    val gradient = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.secondary
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
    ) {

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            val composition by rememberLottieComposition(
                LottieCompositionSpec.RawRes(R.raw.logo_animation)
            )

            LottieAnimation(
                composition = composition,
                iterations = 1, // One-time animation
                modifier = Modifier
                    .size(190.dp)
                    .alpha(logoAlpha)
            )

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Campus.Net",
                fontSize = 32.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .offset(y = textOffsetY)
                    .alpha(textAlpha)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Developed by Hemant Sharma",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(4.dp))

        }
    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    CampusNetTheme {
        SplashScreen(
            onNavigateToLogin = {},
            onNavigateToPendingApproval = {},
            onNavigateToStudentDashboard = {},
            onNavigateToFacultyDashboard = {},
            onNavigateToAdminDashboard = {},
            isLoggedIn = false,
            userApproved = null,
            userRole = null
        )
    }
}
