package com.dwikyandhika0030.saham.util

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight

@Composable
fun DisplayAlertDialog(
    title: String,
    message: String,
    confirmText: String  = "Ya",
    dismissText: String  = "Batal",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    isDestructive: Boolean = false
) {
    AlertDialog(
        onDismissRequest  = onDismiss,
        containerColor    = Color(0xFF1A1F2E),
        titleContentColor = Color(0xFFE8EAF6),
        textContentColor  = Color(0xFFB0BEC5),
        title = { Text(title, fontWeight=FontWeight.Bold,
            style=MaterialTheme.typography.titleMedium) },
        text  = { Text(message, style=MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(onClick=onConfirm, modifier=Modifier.fillMaxWidth(.45f),
                colors=ButtonDefaults.buttonColors(
                    containerColor=if(isDestructive) Color(0xFFEF5350) else Color(0xFF00BCD4))) {
                Text(confirmText, color=Color.White, fontWeight=FontWeight.SemiBold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick=onDismiss, modifier=Modifier.fillMaxWidth(.45f),
                colors=ButtonDefaults.outlinedButtonColors(contentColor=Color(0xFFB0BEC5))) {
                Text(dismissText)
            }
        }
    )
}