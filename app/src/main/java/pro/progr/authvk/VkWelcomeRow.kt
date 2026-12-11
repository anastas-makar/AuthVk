package pro.progr.authvk

import androidx.compose.material.AlertDialog
import androidx.compose.material.Checkbox
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Person
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource

@Composable
fun VkWelcomeRow(
    name: String?,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    onDeleteAccount: (() -> Unit)? = null
) {
    var showActionsDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    var deleteAccountSelected by remember { mutableStateOf(false) }
    val display = name?.trim().takeUnless { it.isNullOrEmpty() } ?: stringResource(R.string.friend)

    if (showActionsDialog) {
        AlertDialog(
            onDismissRequest = { showActionsDialog = false; deleteAccountSelected = false },
            title = { Text(stringResource(R.string.account_action_title)) },
            text = {
                androidx.compose.foundation.layout.Column {
                    Text(stringResource(R.string.logout_confirmation))
                    if (onDeleteAccount != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = deleteAccountSelected,
                                onCheckedChange = { deleteAccountSelected = it }
                            )
                            Text(stringResource(R.string.delete_account_option))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showActionsDialog = false
                    if (deleteAccountSelected && onDeleteAccount != null) {
                        showDeleteConfirmation = true
                    } else {
                        onLogout()
                    }
                    deleteAccountSelected = false
                }) {
                    Text(
                        stringResource(
                            if (deleteAccountSelected && onDeleteAccount != null) R.string.continue_label
                            else R.string.logout
                        )
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showActionsDialog = false; deleteAccountSelected = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text(stringResource(R.string.delete_account_confirm_title)) },
            text = { Text(stringResource(R.string.delete_account_confirm_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirmation = false
                    onDeleteAccount?.invoke()
                }) {
                    Text(stringResource(R.string.delete_account_action))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmation = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.Person,
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.welcome_user, display),
            style = MaterialTheme.typography.body2,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.weight(1f))
        TextButton(onClick = { showActionsDialog = true }) {
            Icon(Icons.AutoMirrored.Outlined.Logout,
                contentDescription = stringResource(R.string.logout),
                modifier = Modifier.wrapContentSize(),
                tint = Color.DarkGray)
        }
    }
}
