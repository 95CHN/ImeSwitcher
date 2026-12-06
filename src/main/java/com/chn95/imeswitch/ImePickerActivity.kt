package com.chn95.imeswitch

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.ComponentActivity

/**
 * Invisible activity used by the Quick Settings tile.
 *
 * Android refuses background activity launches from a tile on newer releases, so the tile
 * starts this transparent activity first. The input-method picker is only accepted once this
 * process is the current IME client, which requires an active input connection: a tiny
 * transparent [EditText] provides that without ever showing a keyboard. The request is made a
 * short moment after window focus, because ViewRootImpl registers the focus with
 * InputMethodManagerService right after [onWindowFocusChanged] returns.
 *
 * The system picker dialog is attached to this activity's window, so the activity must outlive
 * it. The picker takes window focus while it is shown; when focus comes back, the picker is
 * gone and this activity can finish.
 */
class ImePickerActivity : ComponentActivity() {

    private val handler = Handler(Looper.getMainLooper())
    private var requested = false
    private var pickerTookFocus = false
    private lateinit var focusAnchor: EditText

    private val pickerRequest = Runnable { requestPicker() }
    private val giveUp = Runnable { finish() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setDimAmount(0f)
        window.setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN or
                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING,
        )

        // A focused editor turns this app into the current IME client, which
        // InputMethodManagerService requires before it accepts showInputMethodPicker().
        val root = FrameLayout(this)
        focusAnchor = EditText(this).apply {
            alpha = 0f
            isFocusable = true
            isFocusableInTouchMode = true
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            setShowSoftInputOnFocus(false)
            importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO
            layoutParams = FrameLayout.LayoutParams(1, 1)
        }
        root.addView(focusAnchor)
        setContentView(root)

        // Late fallback for abnormal launches where no window focus ever arrives.
        handler.postDelayed(pickerRequest, 2000L)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            if (requested && pickerTookFocus) {
                // The picker closed and focus came back; get out of the way.
                handler.removeCallbacksAndMessages(null)
                finish()
                return
            }
            if (!requested) {
                focusAnchor.requestFocus()
                handler.removeCallbacks(pickerRequest)
                handler.postDelayed(pickerRequest, FOCUS_SETTLE_DELAY_MS)
            }
        } else if (requested) {
            // The picker dialog took focus. Stay alive, otherwise it closes with us.
            pickerTookFocus = true
            handler.removeCallbacks(giveUp)
            handler.postDelayed(giveUp, MAX_PICKER_LIFETIME_MS)
        }
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private fun requestPicker() {
        if (requested) return
        requested = true
        handler.removeCallbacks(pickerRequest)
        if (!hasWindowFocus()) {
            finish()
            return
        }

        val shown = ImeUtils.showPicker(this)
        if (!shown) {
            Toast.makeText(this, R.string.picker_error, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Safety net in case the picker never reports its focus change back to us.
        handler.postDelayed(giveUp, MAX_PICKER_LIFETIME_MS)
    }

    private companion object {
        const val FOCUS_SETTLE_DELAY_MS = 300L
        const val MAX_PICKER_LIFETIME_MS = 30_000L
    }
}
