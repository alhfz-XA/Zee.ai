package com.zeeai.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zeeai.app.ui.components.FloatingCard
import com.zeeai.app.ui.theme.LocalZeePalette
import com.zeeai.app.ui.theme.PlusJakartaSans

@Composable
fun LoginScreen(
    isLoading: Boolean,
    errorMessage: String?,
    onGoogleLoginClick: () -> Unit
) {
    val palette = LocalZeePalette.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 28.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top center: small white floating card with grey text "ZEEE.AI"
        FloatingCard(
            cornerRadius = 20.dp,
            modifier = Modifier.padding(top = 12.dp)
        ) {
            Text(
                text = "ZEEE.AI",
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                letterSpacing = 1.2.sp,
                color = palette.textSecondary,
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 14.dp)
            )
        }

        // Middle: intentionally EMPTY, clean
        Spacer(modifier = Modifier.weight(1f))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!errorMessage.isNullOrBlank()) {
                Text(
                    text = errorMessage,
                    fontFamily = PlusJakartaSans,
                    fontSize = 12.sp,
                    color = palette.textSecondary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            // Bottom: large white floating pill button, black bold text "Login untuk memulai"
            FloatingCard(
                cornerRadius = 32.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clickable(enabled = !isLoading, onClick = onGoogleLoginClick)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isLoading) "Memuat..." else "Login untuk memulai",
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = palette.textPrimary
                    )
                }
            }
        }
    }
}
