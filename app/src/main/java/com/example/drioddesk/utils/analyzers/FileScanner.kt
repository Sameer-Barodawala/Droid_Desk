package com.example.drioddesk.utils.analyzers

import android.os.Environment
import com.example.drioddesk.utils.helpers.Constants
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class FileScanner {

    data class FileInfo(
        val name: String,
        val path: String,
        val size: Long,
        val extension: String,
        val lastModified: Long,
        val isRisky: Boolean,
        val riskLevel: String
    )

    // Scan download folder
    fun scanDownloads(): List<FileInfo> {
        val downloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val files = mutableListOf<FileInfo>()

        if (downloadDir.exists()) {
            downloadDir.listFiles()?.forEach { file ->
                if (file.isFile) {
                    files.add(createFileInfo(file))
                }
            }
        }

        return files.sortedByDescending { it.lastModified }
    }

    // Scan specific directory
    fun scanDirectory(directoryPath: String): List<FileInfo> {
        val directory = File(directoryPath)
        val files = mutableListOf<FileInfo>()

        if (directory.exists() && directory.isDirectory) {
            directory.listFiles()?.forEach { file ->
                if (file.isFile) {
                    files.add(createFileInfo(file))
                }
            }
        }

        return files.sortedByDescending { it.lastModified }
    }

    // Create FileInfo from File
    private fun createFileInfo(file: File): FileInfo {
        val extension = file.extension.lowercase()
        val isRisky = isRiskyExtension(extension)
        val riskLevel = determineRiskLevel(file, isRisky)

        return FileInfo(
            name = file.name,
            path = file.absolutePath,
            size = file.length(),
            extension = extension,
            lastModified = file.lastModified(),
            isRisky = isRisky,
            riskLevel = riskLevel
        )
    }

    // Check if extension is risky
    private fun isRiskyExtension(extension: String): Boolean {
        return Constants.RISKY_FILE_EXTENSIONS.contains(".$extension")
    }

    // Determine risk level
    private fun determineRiskLevel(file: File, isRisky: Boolean): String {
        return when {
            isRisky -> Constants.RISK_HIGH
            file.length() > Constants.LARGE_FILE_SIZE_MB * 1024 * 1024 -> Constants.RISK_MEDIUM
            else -> Constants.RISK_LOW
        }
    }

    // Get files by risk level
    fun getFilesByRiskLevel(riskLevel: String): List<FileInfo> {
        return scanDownloads().filter { it.riskLevel == riskLevel }
    }

    // Get recent files (last 7 days)
    fun getRecentFiles(days: Int = 7): List<FileInfo> {
        val cutoffTime = System.currentTimeMillis() - (days * 24 * 60 * 60 * 1000L)
        return scanDownloads().filter { it.lastModified >= cutoffTime }
    }

    // Get large files
    fun getLargeFiles(minSizeMB: Int = 50): List<FileInfo> {
        val minSize = minSizeMB * 1024 * 1024L
        return scanDownloads().filter { it.size >= minSize }
    }

    // Format file size
    fun formatSize(bytes: Long): String {
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        val gb = mb / 1024.0

        return when {
            gb >= 1 -> String.format("%.2f GB", gb)
            mb >= 1 -> String.format("%.2f MB", mb)
            kb >= 1 -> String.format("%.2f KB", kb)
            else -> "$bytes B"
        }
    }

    // Format date
    fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    // Get file icon based on extension
    fun getFileIcon(extension: String): String {
        return when (extension.lowercase()) {
            "pdf" -> "📄"
            "doc", "docx" -> "📝"
            "xls", "xlsx" -> "📊"
            "ppt", "pptx" -> "📽️"
            "jpg", "jpeg", "png", "gif" -> "🖼️"
            "mp3", "wav", "flac" -> "🎵"
            "mp4", "avi", "mkv" -> "🎬"
            "zip", "rar", "7z" -> "🗜️"
            "apk" -> "📱"
            "exe" -> "⚙️"
            else -> "📁"
        }
    }

    // Delete file
    fun deleteFile(filePath: String): Boolean {
        return try {
            val file = File(filePath)
            file.delete()
        } catch (e: Exception) {
            false
        }
    }

    // Get total size of all files
    fun getTotalSize(): Long {
        return scanDownloads().sumOf { it.size }
    }

    // Get file count by extension
    fun getFileCountByExtension(): Map<String, Int> {
        val files = scanDownloads()
        return files.groupingBy { it.extension }.eachCount()
    }

    // Search files by name
    fun searchFiles(query: String): List<FileInfo> {
        return scanDownloads().filter {
            it.name.contains(query, ignoreCase = true)
        }
    }

    // Get oldest files
    fun getOldestFiles(count: Int = 10): List<FileInfo> {
        return scanDownloads().sortedBy { it.lastModified }.take(count)
    }
}