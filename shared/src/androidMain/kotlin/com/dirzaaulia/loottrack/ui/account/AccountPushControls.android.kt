package com.dirzaaulia.loottrack.ui.account

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.push_disable
import loottrack.shared.generated.resources.push_enable
import org.jetbrains.compose.resources.stringResource

@Composable
internal actual fun AccountPushControls(state: AccountUiState, onAction: (AccountAction) -> Unit) {
    val context = LocalContext.current
    val action by rememberUpdatedState(onAction)
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        action(if (granted) AccountAction.EnablePush else AccountAction.PermissionDenied)
    }
    OutlinedButton(
        onClick = {
            when {
                state.pushEnabled -> action(AccountAction.DisablePush)

                Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                    PackageManager.PERMISSION_GRANTED -> action(AccountAction.EnablePush)

                else -> launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        },
        enabled = !state.isBusy,
        modifier = Modifier.minimumInteractiveComponentSize(),
    ) { Text(stringResource(if (state.pushEnabled) Res.string.push_disable else Res.string.push_enable)) }
}
