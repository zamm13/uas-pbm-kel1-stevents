package com.kelompok1.stevents.ui.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.kelompok1.stevents.R

val reminderPresets: List<Int?> = listOf(null, 10, 60, 1440)
private val presetReminderMinutes = setOf(10, 60, 1440)
private const val MAX_CUSTOM_REMINDER_MINUTES = 43_200

fun isCustomReminder(minutes: Int?): Boolean =
    minutes != null && minutes !in presetReminderMinutes

@Composable
fun CustomReminderDialog(
    initialMinutes: Int?,
    onDismissRequest: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var input by rememberSaveable(initialMinutes) {
        mutableStateOf(initialMinutes?.toString().orEmpty())
    }
    var showError by rememberSaveable { mutableStateOf(false) }
    val rangeMessage = stringResource(R.string.rentang_pengingat)

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(stringResource(R.string.pengingat_kustom)) },
        text = {
            OutlinedTextField(
                value = input,
                onValueChange = { value ->
                    input = value.filter(Char::isDigit).take(6)
                    showError = false
                },
                label = { Text(stringResource(R.string.menit_sebelum_agenda)) },
                placeholder = { Text(stringResource(R.string.contoh_menit)) },
                supportingText = { Text(rangeMessage) },
                isError = showError,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.secondary
                ),
                onClick = {
                    val minutes = input.toIntOrNull()
                    if (minutes == null || minutes !in 1..MAX_CUSTOM_REMINDER_MINUTES) {
                        showError = true
                    } else {
                        onConfirm(minutes)
                        onDismissRequest()
                    }
                }
            ) {
                Text(stringResource(R.string.simpan))
            }
        },
        dismissButton = {
            TextButton(
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.secondary
                ),
                onClick = onDismissRequest
            ) {
                Text(stringResource(R.string.batal))
            }
        }
    )
}
