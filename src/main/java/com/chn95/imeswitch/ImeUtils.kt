package com.chn95.imeswitch

import android.content.Context
import android.provider.Settings
import android.view.inputmethod.InputMethodManager

/**
 * Small helpers around the platform input-method APIs.
 *
 * Everything here relies on public Android APIs, so no root or Shizuku access is required.
 */
object ImeUtils {

    /**
     * Returns a human-readable label for the input method that is currently selected.
     */
    fun currentImeLabel(context: Context): String {
        val fallback = context.getString(R.string.ime_fallback)
        val imm = context.getSystemService(InputMethodManager::class.java) ?: return fallback
        val defaultId = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.DEFAULT_INPUT_METHOD,
        )
        val imes = imm.enabledInputMethodList
        val info = imes.firstOrNull { it.id == defaultId } ?: imes.firstOrNull() ?: return fallback
        val label = info.loadLabel(context.packageManager)?.toString().orEmpty()
        return label.ifBlank { info.packageName.ifBlank { fallback } }
    }

    /**
     * Opens the native Android input-method picker.
     *
     * @return true when the platform accepted the request.
     */
    fun showPicker(context: Context): Boolean {
        val imm = context.getSystemService(InputMethodManager::class.java) ?: return false
        return try {
            imm.showInputMethodPicker()
            true
        } catch (_: Throwable) {
            false
        }
    }
}
