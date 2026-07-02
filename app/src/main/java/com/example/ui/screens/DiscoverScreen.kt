package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppPrimary
import com.example.data.FirebaseManager
import com.example.data.FirebaseChannel
import com.example.ui.NotesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(
    viewModel: NotesViewModel,
    onChannelClick: (String, Int) -> Unit,
    paddingValues: PaddingValues
) {
    val firebaseChannels by FirebaseManager.discoverChannels.collectAsState()
    val currentUserId = com.example.data.AuthState.currentUser?.id ?: "anonymous"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
    ) {
        TopAppBar(
            title = { Text("Discover Channels", color = Color.White) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = AppPrimary)
        )
        
        if (firebaseChannels.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No channels available. Create one to get started!", color = MaterialTheme.colorScheme.onBackground)
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(firebaseChannels) { channel ->
                    ChannelItem(
                        channel = channel,
                        currentUserId = currentUserId,
                        onClick = { onChannelClick(channel.name, channel.memberCount) }
                    )
                    HorizontalDivider(color = com.example.ui.theme.DividerColor, thickness = 1.dp)
                }
            }
        }
    }
}

@Composable
fun ChannelItem(channel: FirebaseChannel, currentUserId: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(AppPrimary.copy(alpha = 0.8f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (channel.name.isNotBlank()) channel.name.take(2).uppercase() else "CH",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = channel.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "${channel.memberCount} subscribers",
                fontSize = 12.sp,
                color = com.example.ui.theme.TextSecondary
            )
        }
        
        if (channel.createdBy == currentUserId && currentUserId != "anonymous") {
            SuggestionChip(
                onClick = {},
                label = { Text("My Channel", fontSize = 10.sp) },
                colors = SuggestionChipDefaults.suggestionChipColors(
                    containerColor = AppPrimary.copy(alpha = 0.1f),
                    labelColor = AppPrimary
                ),
                border = null
            )
        } else {
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Join Channel",
                tint = com.example.ui.theme.TextSecondary
            )
        }
    }
}
