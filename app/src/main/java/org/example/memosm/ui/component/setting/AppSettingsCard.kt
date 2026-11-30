package org.example.memosm.ui.component.setting

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import android.os.Build
import kotlinx.coroutines.launch
import org.example.memosm.ui.component.LocalNetworkPermission
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.example.memosm.R
import org.example.memosm.model.MemoEditGesture
import org.example.memosm.viewmodel.AppSettings

enum class AppSettingsCategory { GENERAL, APPEARANCE, LINK_PREVIEWS, NETWORK }

@Composable
fun AppSettingsCard(
    settings: AppSettings,
    onPageSizeChange: (Int) -> Unit,
    onHeaderScaleChange: (Float) -> Unit,
    onLinkPreviewEnabledChange: (Boolean) -> Unit,
    onMemoEditGestureChange: suspend (MemoEditGesture) -> Unit,
    category: AppSettingsCategory
) {
    var showPageSizeDialog by rememberSaveable { mutableStateOf(false) }
    val networkPermission = LocalNetworkPermission.current
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        if (category == AppSettingsCategory.LINK_PREVIEWS) {
            SettingToggleRow(
                label = stringResource(R.string.profile_app_settings_link_previews),
                description = stringResource(R.string.profile_app_settings_link_previews_description),
                checked = settings.linkPreviewEnabled,
                onCheckedChange = onLinkPreviewEnabledChange
            )

        }

        if (category == AppSettingsCategory.NETWORK && Build.VERSION.SDK_INT >= 37) {
                ListItem(
                    content = { Text(stringResource(R.string.local_network_permission_title)) },
                    supportingContent = {
                        Text(stringResource(
                            if (networkPermission.granted) R.string.local_network_permission_allowed
                            else R.string.local_network_permission_description
                        ))
                    },
                    trailingContent = { Icon(Icons.Outlined.ChevronRight, contentDescription = null) },
                    modifier = Modifier.clip(RoundedCornerShape(4.dp)).clickable {
                        if (networkPermission.granted) networkPermission.openSettings()
                        else scope.launch { networkPermission.requestAccess() }
                    },
                    colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                )
            }

        if (category == AppSettingsCategory.GENERAL) {
            MemoEditGesturePreference(settings.memoEditGesture, onMemoEditGestureChange)
            SettingsNavigationRow(
                title = stringResource(R.string.profile_app_settings_page_size),
                summary = settings.pageSize.toString(),
                onClick = { showPageSizeDialog = true },
            )
        }

        if (category == AppSettingsCategory.APPEARANCE) {
            ListItem(
                modifier = Modifier.clip(RoundedCornerShape(4.dp)),
                content = { Text(stringResource(R.string.profile_app_settings_header_scale)) },
                supportingContent = {
                    Column {
                        Text(
                            text = String.format(
                                stringResource(R.string.profile_app_settings_header_scale_format),
                                settings.headerScale
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val sliderState = remember { SliderState(value = settings.headerScale, steps = 14, trackRange = 0.5f..2.0f) }
                        LaunchedEffect(settings.headerScale) { sliderState.value = settings.headerScale }
                        Slider(state = sliderState, onValueChange = onHeaderScaleChange)
                    }
                },
                colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
            )
        }
    }

    if (showPageSizeDialog) {
        var textValue by rememberSaveable { mutableStateOf(settings.pageSize.toString()) }
        var isError by rememberSaveable { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showPageSizeDialog = false },
            title = { Text(stringResource(R.string.profile_app_settings_page_size)) },
            text = {
                OutlinedTextField(
                    value = textValue,
                    onValueChange = { newValue ->
                        textValue = newValue
                        val parsed = newValue.toIntOrNull()
                        isError = parsed == null || parsed < 1
                    },
                    label = { Text(stringResource(R.string.profile_app_settings_page_size_hint)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    isError = isError,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val parsed = textValue.toIntOrNull()
                        if (parsed != null && parsed >= 1) {
                            onPageSizeChange(parsed)
                            showPageSizeDialog = false
                        }
                    },
                    enabled = !isError && textValue.isNotBlank()
                ) {
                    Text(stringResource(R.string.common_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showPageSizeDialog = false }) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        )
    }
}

@Composable
private fun MemoEditGesturePreference(
    current: MemoEditGesture,
    onSave: suspend (MemoEditGesture) -> Unit,
) {
    var showDialog by rememberSaveable { mutableStateOf(false) }
    val title = stringResource(R.string.memo_edit_gesture)
    SettingsNavigationRow(
        title = title,
        summary = stringResource(current.labelRes),
        onClick = { showDialog = true },
    )
    if (showDialog) {
        var selected by rememberSaveable { mutableStateOf(current) }
        SettingsPreferenceDialog(
            title = title,
            saveError = stringResource(R.string.memo_edit_gesture_save_error),
            onDismiss = { showDialog = false },
            onSave = { onSave(selected) },
        ) {
            Column(Modifier.selectableGroup()) {
                MemoEditGesture.entries.forEach { gesture ->
                    SettingsChoiceRow(selected = selected == gesture, onClick = { selected = gesture }) {
                        Text(stringResource(gesture.labelRes))
                    }
                }
            }
        }
    }
}

private val MemoEditGesture.labelRes: Int
    get() = when (this) {
        MemoEditGesture.NONE -> R.string.memo_edit_gesture_none
        MemoEditGesture.SINGLE_TAP -> R.string.memo_edit_gesture_single_tap
        MemoEditGesture.DOUBLE_TAP -> R.string.memo_edit_gesture_double_tap
        MemoEditGesture.LONG_PRESS -> R.string.memo_edit_gesture_long_press
    }
