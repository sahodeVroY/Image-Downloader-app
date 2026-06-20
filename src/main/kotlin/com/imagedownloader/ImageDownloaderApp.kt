package com.imagedownloader

import kotlinx.coroutines.*
import java.io.File
import java.io.FileOutputStream
import java.net.URL
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Main application class for the Image Downloader
 * Uses console interface and Kotlin coroutines for background operations
 */
class ImageDownloaderApp {
    
    // Directory to save downloaded images
    private val downloadDir = File("downloaded_images")
    
    init {
        // Create the download directory if it doesn't exist
        if (!downloadDir.exists()) {
            downloadDir.mkdirs()
        }
    }
    
    /**
     * Main application entry point
     */
    fun run(args: Array<String>) {
        println("=".repeat(50))
        println("    Welcome to Image Downloader Application")
        println("=".repeat(50))
        println()
        
        if (args.isNotEmpty()) {
            // If URL provided as command line argument, download it
            val url = args[0]
            println("Downloading image from: $url")
            downloadImage(url)
        } else {
            // Interactive mode
            runInteractiveMode()
        }
    }
    
    /**
     * Interactive mode for entering URLs
     */
    private fun runInteractiveMode() {
        println("Interactive mode - Enter URLs one by one, or 'quit' to exit")
        println("Example: https://example.com/image.jpg")
        println()
        
        while (true) {
            try {
                print("Enter image URL (or 'quit' to exit): ")
                val input = readLine()?.trim()
                
                if (input == null || input.equals("quit", ignoreCase = true)) {
                    println("Thank you for using Image Downloader!")
                    break
                }
                
                if (input.isEmpty()) {
                    println("Please enter a valid URL.")
                    continue
                }
                
                downloadImage(input)
                
            } catch (e: Exception) {
                println("Error: ${e.message}")
            }
            
            println()
        }
    }
    
    /**
     * Download image from the provided URL
     * Uses coroutines to perform the download in the background
     */
    private fun downloadImage(url: String) {
        println("Starting download...")
        
        // Launch coroutine for background download
        runBlocking {
            try {
                val imageFile = downloadImageFromUrl(url)
                println("✅ Image downloaded successfully!")
                println("📁 Saved as: ${imageFile.absolutePath}")
                println("📏 File size: ${formatFileSize(imageFile.length())}")
                
            } catch (e: Exception) {
                println("❌ Error downloading image: ${e.message}")
            }
        }
    }
    
    /**
     * Download image from URL and save to local file
     * @param urlString The URL of the image to download
     * @return The downloaded file
     */
    private suspend fun downloadImageFromUrl(urlString: String): File {
        val url = URL(urlString)
        val connection = url.openConnection()
        
        // Get file extension from URL or content type
        val contentType = connection.contentType
        val fileExtension = when {
            contentType?.contains("jpeg") == true || contentType?.contains("jpg") == true -> ".jpg"
            contentType?.contains("png") == true -> ".png"
            contentType?.contains("gif") == true -> ".gif"
            contentType?.contains("webp") == true -> ".webp"
            urlString.contains(".") -> {
                val lastDot = urlString.lastIndexOf('.')
                if (lastDot > 0) urlString.substring(lastDot) else ".jpg"
            }
            else -> ".jpg"
        }
        
        // Generate unique filename with timestamp
        val timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
        val fileName = "image_${timestamp}${fileExtension}"
        val file = File(downloadDir, fileName)
        
        // Download the image
        connection.getInputStream().use { inputStream ->
            FileOutputStream(file).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
        }
        
        return file
    }
    
    /**
     * Format file size in human readable format
     */
    private fun formatFileSize(bytes: Long): String {
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        val gb = mb / 1024.0
        
        return when {
            gb >= 1 -> "%.2f GB".format(gb)
            mb >= 1 -> "%.2f MB".format(mb)
            kb >= 1 -> "%.2f KB".format(kb)
            else -> "$bytes bytes"
        }
    }
    
    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            val app = ImageDownloaderApp()
            app.run(args)
        }
    }
}

