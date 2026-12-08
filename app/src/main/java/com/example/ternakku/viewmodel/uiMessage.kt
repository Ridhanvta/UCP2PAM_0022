package com.example.ternakku.viewmodel

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

sealed interface UiMessage {
    data class Resource(@param:StringRes val resId: Int) : UiMessage
    data class Text(val value: String) : UiMessage
}

@Composable
fun UiMessage.asString(): String {
    return when (this) {
        is UiMessage.Resource -> stringResource(id = resId)
        is UiMessage.Text -> value
    }
}
