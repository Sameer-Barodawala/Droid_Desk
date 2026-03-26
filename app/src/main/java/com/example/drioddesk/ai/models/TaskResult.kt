package com.example.drioddesk.ai.models

/**
 * Result from task execution
 * Contains the results of what the pet did (scanned emails, checked security, etc.)
 */
data class TaskResult(
    val success: Boolean,                       // Did the task succeed?
    val data: Map<String, Any> = emptyMap(),   // Task output data
    val message: String = "",                   // Human-readable result
    val error: String? = null                   // Error message if failed
) {
    companion object {
        /**
         * Create an empty/no-action result
         */
        fun empty() = TaskResult(
            success = true,
            message = "No action needed"
        )

        /**
         * Create a failure result
         */
        fun failure(errorMessage: String) = TaskResult(
            success = false,
            message = "",
            error = errorMessage
        )

        /**
         * Create a success result
         */
        fun success(message: String = "", data: Map<String, Any> = emptyMap()) = TaskResult(
            success = true,
            message = message,
            data = data
        )
    }
}