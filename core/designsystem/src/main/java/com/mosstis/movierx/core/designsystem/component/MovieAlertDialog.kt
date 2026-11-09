package com.mosstis.movierx.core.designsystem.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.mosstis.movierx.core.designsystem.theme.MovieTheme

/** 버튼이 하나인 알럿. */
@Composable
fun MovieAlertDialog(
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    onDismissRequest: () -> Unit = {},
) {
    MovieAlertDialogContent(
        message = message,
        title = title,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        confirmButton = {
            MovieAlertDialogButton(
                text = confirmText,
                onClick = onConfirm,
            )
        },
        dismissButton = null,
    )
}

/** 버튼이 두 개인 알럿. */
@Composable
fun MovieAlertDialog(
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    dismissText: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    onDismissRequest: () -> Unit = {},
) {
    MovieAlertDialogContent(
        message = message,
        title = title,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        confirmButton = {
            MovieAlertDialogButton(
                text = confirmText,
                onClick = onConfirm,
            )
        },
        dismissButton = {
            MovieAlertDialogButton(
                text = dismissText,
                onClick = onDismiss,
            )
        },
    )
}

@Composable
private fun MovieAlertDialogContent(
    message: String,
    title: String?,
    onDismissRequest: () -> Unit,
    modifier: Modifier,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)?,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = confirmButton,
        modifier = modifier,
        dismissButton = dismissButton,
        title = title?.let { text ->
            {
                Text(
                    text = text,
                    style = MovieTheme.typography.sectionTitle,
                )
            }
        },
        text = {
            Text(
                text = message,
                style = MovieTheme.typography.body,
            )
        },
        containerColor = MovieTheme.colors.sheetBg,
        titleContentColor = MovieTheme.colors.white,
        textContentColor = MovieTheme.colors.subText,
    )
}

@Composable
private fun MovieAlertDialogButton(
    text: String,
    onClick: () -> Unit,
) {
    TextButton(
        onClick = onClick,
        colors = ButtonDefaults.textButtonColors(
            contentColor = MovieTheme.colors.white,
        ),
    ) {
        Text(
            text = text,
            style = MovieTheme.typography.sectionTitle,
        )
    }
}

@Preview
@Composable
private fun MovieAlertDialogOneButtonPreview() {
    MovieTheme {
        MovieAlertDialog(
            title = "알림",
            message = "메시지를 입력하세요.",
            confirmText = "확인",
            onConfirm = {},
        )
    }
}

@Preview
@Composable
private fun MovieAlertDialogTwoButtonPreview() {
    MovieTheme {
        MovieAlertDialog(
            message = "메시지를 입력하세요.",
            confirmText = "확인",
            onConfirm = {},
            dismissText = "취소",
            onDismiss = {},
        )
    }
}
