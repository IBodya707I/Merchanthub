package com.example.merchant_hub.ui.common

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.merchant_hub.ui.theme.AppTheme
import com.example.merchant_hub.ui.theme.Red400
import com.example.merchant_hub.ui.theme.Red500

@Composable
fun CreateCustomerDialog(
    isUk: Boolean,
    isSubmitting: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onConfirm: (fullName: String, phone: String, email: String) -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("+380") }
    var email by remember { mutableStateOf("") }

    val canSubmit = !isSubmitting &&
        fullName.trim().length >= 2 &&
        phone.filter { it.isDigit() }.length >= 8

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AppTheme.colors.primaryButton,
        unfocusedBorderColor = AppTheme.colors.cardBorder,
        focusedContainerColor = AppTheme.colors.subCardBg,
        unfocusedContainerColor = AppTheme.colors.subCardBg
    )

    AlertDialog(
        onDismissRequest = {
            if (!isSubmitting) onDismiss()
        },
        containerColor = AppTheme.colors.cardBg,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = if (isUk) "Новий клієнт" else "New Customer",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    enabled = !isSubmitting,
                    singleLine = true,
                    label = {
                        Text(
                            text = if (isUk) "Ім'я та прізвище *" else "Full Name *",
                            fontSize = 12.sp
                        )
                    },
                    placeholder = {
                        Text(
                            text = if (isUk) "Олена Коваль" else "Olena Koval",
                            fontSize = 12.sp
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    enabled = !isSubmitting,
                    singleLine = true,
                    label = {
                        Text(
                            text = if (isUk) "Телефон (+380...) *" else "Phone (+380...) *",
                            fontSize = 12.sp
                        )
                    },
                    placeholder = {
                        Text(
                            text = "+380501234567",
                            fontSize = 12.sp
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    enabled = !isSubmitting,
                    singleLine = true,
                    label = {
                        Text(
                            text = if (isUk) "Email (необов'язково)" else "Email (optional)",
                            fontSize = 12.sp
                        )
                    },
                    placeholder = {
                        Text(
                            text = "client@example.com",
                            fontSize = 12.sp
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                if (!errorMessage.isNullOrBlank()) {
                    val info = formatUiError(errorMessage, isUk)
                    Text(
                        text = info.description.ifBlank { info.title },
                        color = if (AppTheme.colors.isDark) Red400 else Red500,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(fullName.trim(), phone.trim(), email.trim()) },
                enabled = canSubmit,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppTheme.colors.primaryButton,
                    contentColor = Color.White
                )
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = if (isUk) "Створити" else "Create",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSubmitting
            ) {
                Text(
                    text = if (isUk) "Скасувати" else "Cancel",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    )
}
