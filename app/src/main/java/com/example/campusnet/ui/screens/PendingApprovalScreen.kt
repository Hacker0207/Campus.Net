package com.example.campusnet.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.campusnet.data.ApprovalStatus
import com.example.campusnet.data.CampusUser
import com.example.campusnet.data.UserRole
import com.example.campusnet.ui.theme.CampusNetTheme
import com.example.campusnet.ui.theme.StatusPending

@Composable
fun PendingApprovalScreen(
    user: CampusUser?,
    onSignOut: () -> Unit,
    onApproved: (String) -> Unit = {}
) {
    LaunchedEffect(user) {
        if (user?.isApproved == true) {
            onApproved(user.role.name)
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.HourglassEmpty,
                contentDescription = null,
                modifier = Modifier
                    .padding(16.dp)
                    .size(80.dp),
                tint = StatusPending
            )
            Text(
                text = "Pending Approval",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Your account is under review. You will be notified once an administrator approves your access.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(24.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Status",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = user?.approvalStatus?.name ?: ApprovalStatus.PENDING.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = StatusPending
                    )
                    if (user?.email != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = user.email,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            CircularProgressIndicator(
                modifier = Modifier.padding(16.dp),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Checking status in real time…",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth(0.6f)
            ) {
                Text("Sign out")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PendingApprovalScreenPreview() {
    CampusNetTheme {
        PendingApprovalScreen(
            user = CampusUser(
                uid = "123",
                email = "student@example.com",
                displayName = "Student Name",
                role = UserRole.STUDENT,
                approvalStatus = ApprovalStatus.PENDING
            ),
            onSignOut = {},
            onApproved = {}
        )
    }
}
