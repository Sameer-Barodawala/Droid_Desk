package com.example.drioddesk.utils.extensions

import android.content.Context
import android.widget.Toast

/**
 * Extension functions for Context
 */

fun Context.showToast(message: String, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(this, message, duration).show()
}

fun Context.showLongToast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
}