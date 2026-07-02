package com.example.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.NotesViewModel
import com.example.ui.theme.AppPrimary

@Composable
fun MainScreen(
    viewModel: NotesViewModel,
    onChatClick: (Int) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(2) } // default to Chats
    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Contacts, contentDescription = "Contacts") },
                    label = { Text("Contacts") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AppPrimary,
                        selectedTextColor = AppPrimary,
                        indicatorColor = MaterialTheme.colorScheme.surface
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Explore, contentDescription = "Discover") },
                    label = { Text("Discover") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AppPrimary,
                        selectedTextColor = AppPrimary,
                        indicatorColor = MaterialTheme.colorScheme.surface
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = {
                        BadgedBox(badge = { Badge { Text("3") } }) {
                            Icon(Icons.Default.ChatBubble, contentDescription = "Chats")
                        }
                    },
                    label = { Text("Chats") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AppPrimary,
                        selectedTextColor = AppPrimary,
                        indicatorColor = MaterialTheme.colorScheme.surface
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AppPrimary,
                        selectedTextColor = AppPrimary,
                        indicatorColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        when (selectedTab) {
            0 -> ContactsScreen(paddingValues)
            1 -> DiscoverScreen(
                viewModel = viewModel,
                onChannelClick = { channelName, memberCount ->
                    viewModel.joinOrCreateChat(channelName, memberCount) { chatId ->
                        onChatClick(chatId)
                    }
                },
                paddingValues = paddingValues
            )
            2 -> HomeScreenContent(viewModel, onChatClick, { selectedTab = 3 }, paddingValues)
            3 -> ProfileScreen(paddingValues)
        }
    }
}
