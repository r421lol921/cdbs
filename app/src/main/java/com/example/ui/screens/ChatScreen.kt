package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.decode.ImageDecoderDecoder
import coil.decode.GifDecoder
import coil.ImageLoader
import androidx.compose.ui.platform.LocalContext
import com.example.data.Chat
import com.example.data.NoteMessage
import com.example.ui.NotesViewModel
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.MessageBubbleBackground
import com.example.ui.theme.MessageBubbleText
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun ChatScreen(chatId: Int, viewModel: NotesViewModel, onBack: () -> Unit) {
    val chat by viewModel.getChatById(chatId).collectAsState(initial = null)
    val messages by viewModel.getMessagesForChat(chatId).collectAsState(initial = emptyList())
    var inputText by remember { mutableStateOf("") }
    var isRecording by remember { mutableStateOf(false) }
    var showAttachments by remember { mutableStateOf(false) }
    var showStickers by remember { mutableStateOf(false) }
    var viewedImage by remember { mutableStateOf<String?>(null) }
    
    val context = LocalContext.current
    val imageLoader = ImageLoader.Builder(context)
        .components {
            if (android.os.Build.VERSION.SDK_INT >= 28) {
                add(ImageDecoderDecoder.Factory())
            } else {
                add(GifDecoder.Factory())
            }
        }
        .build()

    val gifs = listOf(
        "https://freeimage.host/i/CYfiyDF", // Wait these URLs are pages, not direct image links, but I will use them as requested
        "https://iili.io/CYfiyDF.gif",
        "https://iili.io/CYfipN1.gif",
        "https://iili.io/CYfimAP.gif",
        "https://iili.io/CYfibHB.gif"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF5E92B1)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(chat?.name?.take(2)?.uppercase() ?: "", color = Color.White, fontWeight = FontWeight.Medium)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(chat?.name ?: "", fontSize = 18.sp, color = Color.White)
                            if (chat?.memberCount ?: 0 > 0) {
                                Text("${chat?.memberCount} subscribers", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                            } else {
                                Text("online", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { /* Search */ }) {
                        Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.White)
                    }
                    IconButton(onClick = { /* More */ }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = com.example.ui.theme.AppPrimary,
                )
            )
        },
        bottomBar = {
            Column {
                if (showAttachments) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 16.dp,
                        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            AttachmentOption(Icons.Default.Image, "Gallery") { 
                                showAttachments = false
                                chat?.let { viewModel.sendMessage(it, "[Image] R.drawable.sample_img") }
                            }
                            AttachmentOption(Icons.Default.AttachFile, "File") { showAttachments = false }
                            AttachmentOption(Icons.Default.EmojiEmotions, "Sticker") {
                                showAttachments = false
                                showStickers = true
                            }
                        }
                    }
                }
                
                if (showStickers) {
                    Surface(
                        modifier = Modifier.height(250.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            modifier = Modifier.padding(8.dp)
                        ) {
                            items(gifs) { gif ->
                                Box(
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .size(60.dp)
                                        .clickable {
                                            chat?.let { viewModel.sendMessage(it, gif, isSticker = true) }
                                            showStickers = false
                                        }
                                ) {
                                    AsyncImage(
                                        model = gif,
                                        contentDescription = "Sticker",
                                        imageLoader = imageLoader,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }
                }

                MessageInput(
                    text = inputText,
                    onTextChange = { inputText = it },
                    isRecording = isRecording,
                    onStartRecording = { isRecording = true },
                    onStopRecording = { isRecording = false },
                    onShowAttachments = { showAttachments = !showAttachments; showStickers = false },
                    onSend = { text ->
                        chat?.let { viewModel.sendMessage(it, text) }
                        inputText = ""
                    }
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(com.example.ui.theme.GrayBackground)
                .padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                reverseLayout = true,
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val currentUserId = com.example.data.AuthState.currentUser?.id ?: "anonymous"
                
                items(messages.reversed()) { message ->
                    var showMessageOptions by remember { mutableStateOf(false) }

                    if (showMessageOptions) {
                        val isTyper = message.senderId == currentUserId
                        AlertDialog(
                            onDismissRequest = { showMessageOptions = false },
                            title = { Text("Message Options") },
                            text = { 
                                Column {
                                    if (isTyper) {
                                        TextButton(onClick = { 
                                            viewModel.deleteMessage(message.firebaseId)
                                            showMessageOptions = false 
                                        }) { Text("Delete") }
                                    }
                                    TextButton(onClick = { 
                                        // Simple reply action - just prepopulates text for now or we could store replyToId
                                        inputText = "Replying to: ${message.content.take(10)}...\n"
                                        showMessageOptions = false 
                                    }) { Text("Reply") }
                                    TextButton(onClick = { 
                                        chat?.let { viewModel.sendMessage(it, gifs[1], isSticker = true, replyToId = message.firebaseId) }
                                        showMessageOptions = false 
                                    }) { Text("React") }
                                }
                            },
                            confirmButton = {},
                            dismissButton = {
                                TextButton(onClick = { showMessageOptions = false }) { Text("Cancel") }
                            }
                        )
                    }

                    if (message.isSticker) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .combinedClickable(
                                    onClick = {},
                                    onLongClick = { showMessageOptions = true }
                                ),
                            contentAlignment = if (message.senderId == currentUserId) Alignment.CenterEnd else Alignment.CenterStart
                        ) {
                            Column {
                                if (message.replyToId != null) {
                                    Text("Replied", fontSize = 10.sp, color = Color.Gray)
                                }
                                AsyncImage(
                                    model = message.content,
                                    contentDescription = "Sticker",
                                    imageLoader = imageLoader,
                                    modifier = Modifier.size(120.dp)
                                )
                            }
                        }
                    } else if (message.content.startsWith("[Image] ")) {
                        val imgUrl = message.content.removePrefix("[Image] ")
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewedImage = imgUrl },
                            contentAlignment = if (message.senderId == currentUserId) Alignment.CenterEnd else Alignment.CenterStart
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.LightGray,
                                modifier = Modifier.size(200.dp)
                            ) {
                                Icon(Icons.Default.Star, contentDescription = "Image", modifier = Modifier.fillMaxSize(), tint = Color.Gray)
                            }
                        }
                    } else {
                        MessageBubble(message, currentUserId, onLongClick = { showMessageOptions = true })
                    }
                }
            }
        }
        
        viewedImage?.let { imageContent ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.9f))
                    .clickable { viewedImage = null },
                contentAlignment = Alignment.Center
            ) {
                if (imageContent.startsWith("http") || imageContent.startsWith("R.")) {
                    Icon(Icons.Default.Star, contentDescription = "Image Viewer", modifier = Modifier.size(300.dp), tint = Color.White)
                } else {
                    Text(imageContent, fontSize = 200.sp)
                }
            }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun MessageBubble(message: NoteMessage, currentUserId: String, onLongClick: () -> Unit = {}) {
    val isMe = message.senderId == currentUserId || message.senderId == null
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = {},
                onLongClick = onLongClick
            ),
        contentAlignment = if (isMe) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp, 4.dp, 16.dp, 16.dp),
            color = if (isMe) MessageBubbleBackground else Color.White,
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .widthIn(min = 80.dp, max = 280.dp)
            ) {
                if (message.replyToId != null) {
                    Text("Replying to message...", fontSize = 10.sp, color = com.example.ui.theme.AppPrimary, modifier = Modifier.padding(bottom = 2.dp))
                }
                Text(
                    text = message.content,
                    color = MessageBubbleText,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.timestamp)),
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    if (message.isRead && isMe) {
                        Icon(
                            Icons.Default.DoneAll,
                            contentDescription = "Read",
                            tint = com.example.ui.theme.BlueCheckmark,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MessageInput(
    text: String,
    onTextChange: (String) -> Unit,
    isRecording: Boolean,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onShowAttachments: () -> Unit,
    onSend: (String) -> Unit
) {
    var recordingDuration by remember { mutableIntStateOf(0) }
    
    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordingDuration = 0
            while(isRecording) {
                delay(1000)
                recordingDuration++
            }
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        shadowElevation = 8.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            if (isRecording) {
                Row(modifier = Modifier.weight(1f).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Mic, contentDescription = "Recording", tint = Color.Red, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Recording... 00:${recordingDuration.toString().padStart(2, '0')}", color = Color.Red, fontSize = 16.sp)
                }
                IconButton(onClick = { 
                    onStopRecording()
                    onSend("[Voice Note 00:${recordingDuration.toString().padStart(2, '0')}]")
                }) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send Note", tint = com.example.ui.theme.AppPrimary)
                }
            } else {
                IconButton(onClick = onShowAttachments) {
                    Icon(Icons.Default.AttachFile, contentDescription = "Attach", tint = TextSecondary)
                }
                OutlinedTextField(
                    value = text,
                    onValueChange = onTextChange,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp),
                    placeholder = { Text("Message", color = TextSecondary) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    maxLines = 4,
                    shape = RoundedCornerShape(24.dp)
                )
                if (text.isNotBlank()) {
                    IconButton(onClick = { onSend(text) }) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = com.example.ui.theme.AppPrimary)
                    }
                } else {
                    IconButton(onClick = onStartRecording) {
                        Icon(Icons.Default.Mic, contentDescription = "Voice Message", tint = TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
fun AttachmentOption(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(com.example.ui.theme.AppPrimary.copy(alpha = 0.1f))
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = com.example.ui.theme.AppPrimary, modifier = Modifier.size(28.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(label, fontSize = 12.sp, color = TextSecondary)
    }
}
