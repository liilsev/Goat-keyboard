package com.example.ime

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager

enum class ImeActivationState {
    ACTIVE_DEFAULT,
    ENABLED_NOT_DEFAULT,
    DISABLED
}

object ImeStatusHelper {

    fun getStatus(context: Context): ImeActivationState {
        return try {
            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                ?: return ImeActivationState.DISABLED
            val pkg = context.packageName
            val enabled = imm.enabledInputMethodList.any { it.packageName == pkg }
            if (!enabled) return ImeActivationState.DISABLED

            val defaultIme = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.DEFAULT_INPUT_METHOD
            ).orEmpty()
            if (defaultIme.startsWith("$pkg/")) {
                ImeActivationState.ACTIVE_DEFAULT
            } else {
                ImeActivationState.ENABLED_NOT_DEFAULT
            }
        } catch (_: Exception) {
            ImeActivationState.DISABLED
        }
    }

    fun openImeSettings(context: Context) {
        val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun showImePicker(context: Context) {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.showInputMethodPicker()
    }
}
