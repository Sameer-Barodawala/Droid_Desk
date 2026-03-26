package com.example.drioddesk.models

enum class RiskLevel(val value: String, val icon: String, val color: String) {
    LOW("low", "🟢", "#4CAF50"),
    MEDIUM("medium", "🟡", "#FF9800"),
    HIGH("high", "🔴", "#F44336");

    companion object {
        fun fromString(value: String): RiskLevel {
            return values().find { it.value == value.lowercase() } ?: LOW
        }

        fun fromScore(score: Int): RiskLevel {
            return when {
                score >= 7 -> HIGH
                score >= 4 -> MEDIUM
                else -> LOW
            }
        }
    }

    fun getDescription(): String = when (this) {
        HIGH -> "High risk - Immediate action recommended"
        MEDIUM -> "Medium risk - Review when possible"
        LOW -> "Low risk - Routine monitoring"
    }

    fun shouldAlert(): Boolean = this == HIGH

    fun getPriority(): Int = when (this) {
        HIGH -> 3
        MEDIUM -> 2
        LOW -> 1
    }
}