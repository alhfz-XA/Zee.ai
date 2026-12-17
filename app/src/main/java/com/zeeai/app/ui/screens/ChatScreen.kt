package com.zeeai.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zeeai.app.data.ChatMessage
import com.zeeai.app.ui.components.FloatingCard
import com.zeeai.app.ui.components.FloatingCircleButton
import com.zeeai.app.ui.components.SendTriangleIcon
import com.zeeai.app.ui.theme.LocalZeePalette
import com.zeeai.app.ui.theme.PlusJakartaSans

@Composable
fun ChatScreen(
    messages: List<ChatMessage>,
    currentModelName: String,
    isSending: Boolean,
    onOpenSettings: () -> Unit,
    onNewChat: () -> Unit,
    onMicClick: () -> Unit,
    onPlusClick: () -> Unit,
    onSendMessage: (String) -> Unit
) {
    val palette = LocalZeePalette.current
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val extra120PxDp = with(LocalDensity.current) { 120.toDp() }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Chat List with 120px + input clearance at bottom so last bubble is NEVER covered
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 82.dp,
                bottom = 84.dp + extra120PxDp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                ChatBubbleItem(message = msg)
            }
            if (isSending) {
                item {
                    ChatBubbleItem(
                        message = ChatMessage(
                            id = "typing",
                            isUser = false,
                            text = "..."
                        )
                    )
                }
            }
        }

        // Top Bar: Gear (left) & Chat Bubble (right) in floating white circles
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FloatingCircleButton(onClick = onOpenSettings) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "Settings",
                    tint = palette.iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }

            FloatingCircleButton(onClick = onNewChat) {
                Icon(
                    imageVector = Icons.Outlined.ChatBubbleOutline,
                    contentDescription = "New Chat",
                    tint = palette.iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Bottom Input Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Mic button left of input
            FloatingCircleButton(onClick = onMicClick, size = 44.dp) {
                Icon(
                    imageVector = Icons.Outlined.Mic,
                    contentDescription = "Voice",
                    tint = palette.iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Plus button left of input
            FloatingCircleButton(onClick = onPlusClick, size = 44.dp) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = "Attach",
                    tint = palette.iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }

            // White floating pill input with inner grey model pill
            FloatingCard(
                cornerRadius = 28.dp,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (inputText.isEmpty()) {
                            Text(
                                text = "Tanya Zee.ai",
                                fontFamily = PlusJakartaSans,
                                fontSize = 14.sp,
                                color = palette.textSecondary
                            )
                        }
                        BasicTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            singleLine = true,
                            cursorBrush = SolidColor(palette.textPrimary),
                            textStyle = TextStyle(
                                fontFamily = PlusJakartaSans,
                                fontSize = 14.sp,
                                color = palette.textPrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Small grey pill showing current model
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.pillBackground)
                            .clickable(onClick = onOpenSettings)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = currentModelName,
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.sp,
                            color = palette.textSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            // Right white circle with grey triangle send button
            FloatingCircleButton(
                onClick = {
                    val trimmed = inputText.trim()
                    if (trimmed.isNotEmpty() && !isSending) {
                        onSendMessage(trimmed)
                        inputText = ""
                    }
                },
                size = 48.dp
            ) {
                SendTriangleIcon(color = palette.iconTint)
            }
        }
    }
}

@Composable
private fun ChatBubbleItem(message: ChatMessage) {
    val palette = LocalZeePalette.current
    val alignment = if (message.isUser) Alignment.CenterEnd else Alignment.CenterStart
    val surface = if (message.isUser) palette.userBubbleSurface else palette.aiBubbleSurface

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = alignment) {
        FloatingCard(
            cornerRadius = 20.dp,
            surfaceColor = surface,
            modifier = Modifier.widthIn(max = 285.dp)
        ) {
            Text(
                text = message.text,
                fontFamily = PlusJakartaSans,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = if (message.isUser) palette.textPrimary else palette.textSecondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }
    }
}
