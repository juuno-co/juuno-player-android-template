package co.juuno.player.android.services

import android.util.Log
import android.view.KeyEvent

/**
 * Service for handling Konami code input detection.
 * Detects the classic Konami code sequence: Up, Up, Down, Down, Left, Right, Left, Right
 */
class KonamiCodeService {
    
    companion object {
        private const val TAG = "KonamiCodeService"
        private val SECRET_CODE = intArrayOf(
            KeyEvent.KEYCODE_DPAD_UP,    // Up
            KeyEvent.KEYCODE_DPAD_UP,    // Up  
            KeyEvent.KEYCODE_DPAD_DOWN,  // Down
            KeyEvent.KEYCODE_DPAD_DOWN,  // Down
            KeyEvent.KEYCODE_DPAD_LEFT,  // Left
            KeyEvent.KEYCODE_DPAD_RIGHT, // Right
            KeyEvent.KEYCODE_DPAD_LEFT,  // Left
            KeyEvent.KEYCODE_DPAD_RIGHT  // Right
        )
        private const val CODE_TIMEOUT = 5000L // 5 seconds
    }

    interface KonamiCodeListener {
        fun onKonamiCodeDetected()
    }

    private val currentCode = IntArray(SECRET_CODE.size)
    private var codeIndex = 0
    private var lastKeyTime = 0L
    private var listener: KonamiCodeListener? = null

    /**
     * Set the listener to be notified when Konami code is detected
     */
    fun setListener(listener: KonamiCodeListener?) {
        this.listener = listener
    }

    /**
     * Process a key event to check for Konami code sequence
     * 
     * @param keyCode The key code from the key event
     * @param action The action from the key event  
     * @return true if key was consumed (part of potential Konami sequence), false otherwise
     */
    fun processKeyEvent(keyCode: Int, action: Int): Boolean {
        Log.d(TAG, "processKeyEvent: $keyCode action: $action")

        // Only process key up events
        if (action != KeyEvent.ACTION_UP) {
            return false
        }

        val currentTime = System.currentTimeMillis()

        // Reset code if timeout exceeded
        if (currentTime - lastKeyTime > CODE_TIMEOUT) {
            Log.d(TAG, "Code timeout exceeded, resetting")
            codeIndex = 0
        }

        lastKeyTime = currentTime

        // Only process DPAD directional keys
        if (isDpadKey(keyCode)) {
            Log.d(TAG, "DPAD key detected: $codeIndex/${SECRET_CODE.size}")

            if (codeIndex < SECRET_CODE.size) {
                currentCode[codeIndex] = keyCode
                codeIndex++

                // Check if code is complete
                if (codeIndex == SECRET_CODE.size) {
                    val isCorrect = checkCode()
                    Log.d(TAG, "Code sequence complete, correct: $isCorrect")
                    if (isCorrect) {
                        listener?.onKonamiCodeDetected()
                    }
                    codeIndex = 0
                }
                return true // Consume the key event
            }
        } else {
            Log.d(TAG, "Non-DPAD key: $keyCode")
        }

        return false
    }

    /**
     * Check if the key code is a DPAD directional key
     */
    private fun isDpadKey(keyCode: Int): Boolean {
        return keyCode == KeyEvent.KEYCODE_DPAD_UP ||
               keyCode == KeyEvent.KEYCODE_DPAD_DOWN ||
               keyCode == KeyEvent.KEYCODE_DPAD_LEFT ||
               keyCode == KeyEvent.KEYCODE_DPAD_RIGHT
    }

    /**
     * Check if the current input sequence matches the Konami code
     */
    private fun checkCode(): Boolean {
        for (i in SECRET_CODE.indices) {
            if (currentCode[i] != SECRET_CODE[i]) {
                return false
            }
        }
        return true
    }

    /**
     * Reset the current input sequence
     */
    fun reset() {
        codeIndex = 0
        lastKeyTime = 0L
        Log.d(TAG, "Konami code sequence reset")
    }
}