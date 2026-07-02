package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Chat
import com.example.ui.NotesViewModel
import com.example.ui.theme.AppPrimary
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import androidx.compose.material.icons.automirrored.filled.ArrowBack

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContent(
    viewModel: NotesViewModel,
    onChatClick: (Int) -> Unit,
    onProfileClick: () -> Unit,
    paddingValues: PaddingValues
) {
    val allChats by viewModel.allChats.collectAsState()
    var showInviteDialog by remember { mutableStateOf(false) }
    var isSearching by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val chats = if (searchQuery.isNotBlank()) {
        allChats.filter { it.name.contains(searchQuery, ignoreCase = true) }
    } else {
        allChats
    }

    var showCreateChatDialog by remember { mutableStateOf(false) }

    if (showCreateChatDialog) {
        var chatName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateChatDialog = false },
            title = { Text("Create Channel / Group") },
            text = {
                Column {
                    OutlinedTextField(
                        value = chatName,
                        onValueChange = { chatName = it },
                        label = { Text("Channel Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (chatName.isNotBlank()) {
                        viewModel.createChat(chatName) { newId ->
                            onChatClick(newId)
                        }
                    }
                    showCreateChatDialog = false
                }) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateChatDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showInviteDialog) {
        var inviteLink by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showInviteDialog = false },
            title = { Text("Enter Invite Link") },
            text = {
                OutlinedTextField(
                    value = inviteLink,
                    onValueChange = { inviteLink = it },
                    label = { Text("Link URL") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showInviteDialog = false
                    if (inviteLink.isNotBlank()) {
                        viewModel.createChat("Invite: ${inviteLink.takeLast(6)}")
                    }
                }) {
                    Text("Join")
                }
            },
            dismissButton = {
                TextButton(onClick = { showInviteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column {
                TopAppBar(
                    title = {
                        if (isSearching) {
                            TextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Search", color = Color.White.copy(alpha = 0.7f)) },
                                singleLine = true,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    cursorColor = Color.White,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onProfileClick() }) {
                                    Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color.White)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Faundry.buzz",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        if (isSearching) {
                            IconButton(onClick = { 
                                isSearching = false 
                                searchQuery = "" 
                            }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                        }
                    },
                    actions = {
                        if (!isSearching) {
                            IconButton(onClick = { showInviteDialog = true }) {
                                Icon(Icons.Default.Add, contentDescription = "Add Invite Link")
                            }
                            IconButton(onClick = { isSearching = true }) {
                                Icon(Icons.Default.Search, contentDescription = "Search")
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = AppPrimary,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White,
                        actionIconContentColor = Color.White
                    )
                )
                FilterTabs(chats.size)
            }
            
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(chats) { chat ->
                    var showOptions by remember { mutableStateOf(false) }
                    ChatItem(
                        chat = chat,
                        onClick = { onChatClick(chat.id) },
                        onLongClick = { showOptions = true }
                    )
                    if (showOptions) {
                        AlertDialog(
                            onDismissRequest = { showOptions = false },
                            title = { Text("Delete Channel") },
                            text = { Text("Are you sure you want to delete \"${chat.name}\" and all of its messages? This cannot be undone.") },
                            confirmButton = {
                                TextButton(onClick = { 
                                    viewModel.deleteChat(chat.id)
                                    showOptions = false 
                                }) {
                                    Text("Delete", color = Color.Red)
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showOptions = false }) {
                                    Text("Cancel")
                                }
                            }
                        )
                    }
                    HorizontalDivider(color = com.example.ui.theme.DividerColor, thickness = 1.dp)
                }
                item {
                    Spacer(modifier = Modifier.height(80.dp)) // space for FAB
                }
            }
        }
        
        FloatingActionButton(
            onClick = { showCreateChatDialog = true },
            containerColor = AppPrimary,
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Default.Edit, contentDescription = "New Note")
        }
    }
}

@Composable
fun FilterTabs(count: Int) {
    val tabs = listOf("All ($count)" to true)
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(tabs) { (text, selected) ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (selected) AppPrimary.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.4f))
                    .clickable { }
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = text,
                    color = if (selected) Color.White else TextSecondary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun OnlineContactsRow() {
    val contacts = listOf("Alice", "Bob", "Charlie", "David", "Eve", "Frank")
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(contacts) { name ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(AppPrimary)
                        .padding(2.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .padding(2.dp)
                        .clip(CircleShape)
                        .background(AppPrimary.copy(alpha = 0.8f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(name.take(1), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(name, fontSize = 12.sp, color = TextSecondary)
            }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun ChatItem(chat: Chat, onClick: () -> Unit, onLongClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(Color(0xFF5E92B1)), // varying colors in real app
            contentAlignment = Alignment.Center
        ) {
            Text(chat.avatarInitials, color = Color.White, fontWeight = FontWeight.Medium, fontSize = 20.sp)
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Content
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (chat.isPinned) {
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = "Pinned",
                        tint = OnlineGreen,
                        modifier = Modifier
                            .size(14.dp)
                            .padding(end = 4.dp)
                    )
                }
                Text(
                    text = chat.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (chat.isVerified) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        Icons.Default.Verified,
                        contentDescription = "Verified",
                        tint = AppPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (chat.memberCount > 0) {
                    Text(
                        text = "${chat.memberCount} subscribers",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    Text(
                        text = " • ",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
                Text(
                    text = chat.lastMessage ?: "No messages yet",
                    color = com.example.ui.theme.TextMessage,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Time and Badge
        Column(horizontalAlignment = Alignment.End) {
            val timeString = if (chat.lastMessageTimestamp > 0) {
                SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(chat.lastMessageTimestamp))
            } else ""
            Text(text = timeString, color = TextSecondary, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(4.dp))
            if (chat.unreadCount > 0) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(OnlineGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = chat.unreadCount.toString(),
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else if (chat.lastMessage != null) {
                // Done All (Checkmarks)
                Icon(
                    Icons.Default.DoneAll,
                    contentDescription = "Read",
                    tint = com.example.ui.theme.BlueCheckmark,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
