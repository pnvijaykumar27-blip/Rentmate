package com.smamove.rentmate.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import android.util.Log
import androidx.core.content.FileProvider
import com.smamove.rentmate.data.remote.ApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import kotlin.math.max

object ImageHelper {
    private const val TAG = "ImageHelper"
    private const val MAX_DIMENSION = 1600
    private const val JPEG_QUALITY = 85

    /**
     * Creates a temporary file in cacheDir and returns its content Uri via FileProvider.
     * Used for capturing camera photos with ActivityResultContracts.TakePicture().
     */
    fun getTempCameraUri(context: Context): Uri {
        val cacheDir = File(context.cacheDir, "camera_images").apply {
            if (!exists()) mkdirs()
        }
        val tempFile = File.createTempFile(
            "camera_${System.currentTimeMillis()}_",
            ".jpg",
            cacheDir
        )
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile
        )
    }

    /**
     * Resolves a stored relative image path (e.g. 'uploads/profiles/user_1.jpg')
     * into a fully qualified HTTP URL matching the active server base URL.
     */
    fun buildFullImageUrl(relativePathOrUrl: String?, baseUrl: String = ApiClient.getBaseUrl()): String {
        if (relativePathOrUrl.isNullOrBlank()) return ""
        val trimmed = relativePathOrUrl.trim()
        if (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("content://", ignoreCase = true) ||
            trimmed.startsWith("file://", ignoreCase = true)
        ) {
            return trimmed
        }

        // Local absolute file paths (Linux/Android starts with '/', Windows starts with Drive letter)
        if (trimmed.startsWith("/") || (trimmed.length > 2 && trimmed[1] == ':')) {
            val localFile = File(trimmed)
            if (localFile.exists()) {
                return localFile.absolutePath
            }
        }

        val host = baseUrl.substringBefore("/api/").removeSuffix("/")
        val cleanPath = trimmed.trimStart('/')
        return "$host/$cleanPath"
    }

    /**
     * Safely reads, downsamples, corrects EXIF orientation, and compresses an image
     * to prevent OutOfMemory (OOM) errors and network bottlenecks on camera photos.
     * Returns a ready-to-send MultipartBody.Part.
     */
    fun compressAndCreateMultipart(
        context: Context,
        uri: Uri,
        partName: String = "photo",
        prefix: String = "upload"
    ): MultipartBody.Part? {
        return try {
            val contentResolver = context.contentResolver

            // 1. Measure dimensions without decoding entire bitmap
            val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOptions)
            } ?: return null

            val rawWidth = boundsOptions.outWidth
            val rawHeight = boundsOptions.outHeight
            if (rawWidth <= 0 || rawHeight <= 0) return null

            var sampleSize = 1
            if (rawWidth > MAX_DIMENSION || rawHeight > MAX_DIMENSION) {
                val halfWidth = rawWidth / 2
                val halfHeight = rawHeight / 2
                while ((halfWidth / sampleSize) >= MAX_DIMENSION && (halfHeight / sampleSize) >= MAX_DIMENSION) {
                    sampleSize *= 2
                }
            }

            // 2. Decode downsampled bitmap into memory
            val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val sampledBitmap = contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            } ?: return null

            // 3. Check and apply EXIF rotation (especially device camera captures)
            var finalBitmap = sampledBitmap
            try {
                contentResolver.openInputStream(uri)?.use { exifStream ->
                    val exif = ExifInterface(exifStream)
                    val orientation = exif.getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                    val rotationDegrees = when (orientation) {
                        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                        else -> 0f
                    }
                    if (rotationDegrees != 0f) {
                        val matrix = Matrix().apply { postRotate(rotationDegrees) }
                        val rotated = Bitmap.createBitmap(
                            sampledBitmap, 0, 0, sampledBitmap.width, sampledBitmap.height, matrix, true
                        )
                        if (rotated != sampledBitmap) {
                            sampledBitmap.recycle()
                            finalBitmap = rotated
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "EXIF rotation reading skipped", e)
            }

            // 4. Compress to safe temporary cache file
            val cacheDir = File(context.cacheDir, "multipart_cache").apply {
                if (!exists()) mkdirs()
            }
            val targetFile = File(cacheDir, "${prefix}_${System.currentTimeMillis()}.jpg")
            val fos = FileOutputStream(targetFile)
            finalBitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, fos)
            fos.flush()
            fos.close()
            finalBitmap.recycle()

            val requestBody = targetFile.asRequestBody("image/jpeg".toMediaTypeOrNull())
            MultipartBody.Part.createFormData(partName, targetFile.name, requestBody)
        } catch (e: Exception) {
            Log.e(TAG, "compressAndCreateMultipart failed for uri: $uri", e)
            null
        }
    }

    /**
     * Backward-compatible alias for compressAndCreateMultipart.
     */
    fun uriToMultipart(context: Context, uri: Uri, partName: String = "photo"): MultipartBody.Part? {
        return compressAndCreateMultipart(context, uri, partName, "photo")
    }

    suspend fun uriToBase64(context: Context, uri: Uri): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                    ?: return@withContext Result.failure(Exception("Unable to open image stream."))

                val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeStream(inputStream, null, options)
                inputStream.close()

                val rawWidth = options.outWidth
                val rawHeight = options.outHeight

                var sampleSize = 1
                if (rawWidth > MAX_DIMENSION || rawHeight > MAX_DIMENSION) {
                    val halfWidth = rawWidth / 2
                    val halfHeight = rawHeight / 2
                    while ((halfWidth / sampleSize) >= MAX_DIMENSION && (halfHeight / sampleSize) >= MAX_DIMENSION) {
                        sampleSize *= 2
                    }
                }

                val secondStream: InputStream? = context.contentResolver.openInputStream(uri)
                val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val rawBitmap = BitmapFactory.decodeStream(secondStream, null, decodeOptions)
                secondStream?.close()

                if (rawBitmap == null) {
                    return@withContext Result.failure(Exception("Failed to decode image bitmap."))
                }

                var finalBitmap = rawBitmap
                try {
                    val exifStream = context.contentResolver.openInputStream(uri)
                    if (exifStream != null) {
                        val exif = ExifInterface(exifStream)
                        val orientation = exif.getAttributeInt(
                            ExifInterface.TAG_ORIENTATION,
                            ExifInterface.ORIENTATION_NORMAL
                        )
                        exifStream.close()
                        val rotation = when (orientation) {
                            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                            else -> 0f
                        }
                        if (rotation != 0f) {
                            val matrix = Matrix().apply { postRotate(rotation) }
                            val rotated = Bitmap.createBitmap(
                                rawBitmap, 0, 0, rawBitmap.width, rawBitmap.height, matrix, true
                            )
                            if (rotated != rawBitmap) {
                                rawBitmap.recycle()
                                finalBitmap = rotated
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "EXIF rotation check failed", e)
                }

                val outputStream = ByteArrayOutputStream()
                finalBitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, outputStream)
                val byteArray = outputStream.toByteArray()
                outputStream.close()
                finalBitmap.recycle()

                val base64String = Base64.encodeToString(byteArray, Base64.NO_WRAP)
                Result.success(base64String)
            } catch (e: Exception) {
                Log.e(TAG, "uriToBase64 failed", e)
                Result.failure(e)
            }
        }
    }

    /**
     * Safely reads the selected image from the given Uri using contentResolver.openInputStream(uri)
     * and streams it directly into context.filesDir using FileOutputStream.
     * Returns Result.success(absolutePath) or Result.failure(Exception).
     */
    fun saveProfilePhotoLocally(
        context: Context,
        sourceUri: Uri?,
        userId: String = ""
    ): Result<String> {
        if (sourceUri == null) {
            return Result.failure(IllegalArgumentException("Selected image URI is null"))
        }

        return try {
            val contentResolver = context.contentResolver
            val inputStream = contentResolver.openInputStream(sourceUri)
                ?: return Result.failure(IOException("Cannot open input stream for URI: $sourceUri"))

            // Destination directory in app private internal storage (context.filesDir)
            val photosDir = File(context.filesDir, "profile_photos")
            if (!photosDir.exists() && !photosDir.mkdirs()) {
                return Result.failure(IOException("Failed to create profile_photos directory in internal storage"))
            }

            val safeUserId = if (userId.isNotBlank()) userId else "user"
            val destinationFile = File(photosDir, "profile_${safeUserId}.jpg")

            // Copy stream using FileOutputStream with buffered transfer
            FileOutputStream(destinationFile).use { outputStream ->
                inputStream.use { input ->
                    input.copyTo(outputStream)
                }
            }

            if (!destinationFile.exists() || destinationFile.length() <= 0L) {
                return Result.failure(IOException("Saved image file is missing or empty"))
            }

            Log.d(TAG, "Profile photo saved locally: ${destinationFile.absolutePath} (${destinationFile.length()} bytes)")
            Result.success(destinationFile.absolutePath)
        } catch (e: Exception) {
            Log.e(TAG, "saveProfilePhotoLocally failed for uri: $sourceUri", e)
            Result.failure(e)
        }
    }

    /**
     * Creates a ready-to-send MultipartBody.Part directly from a saved local File.
     */
    fun fileToMultipart(file: File, partName: String = "photo"): MultipartBody.Part? {
        return try {
            if (!file.exists() || file.length() <= 0L) return null
            val requestBody = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
            MultipartBody.Part.createFormData(partName, file.name, requestBody)
        } catch (e: Exception) {
            Log.e(TAG, "fileToMultipart failed for ${file.absolutePath}", e)
            null
        }
    }

    /**
     * Gets the persistent local profile photo file path if it exists on disk.
     */
    fun getLocalProfilePhotoPath(context: Context, userId: String = ""): String? {
        val safeUserId = if (userId.isNotBlank()) userId else "user"
        val targetFile = File(context.filesDir, "profile_photos/profile_${safeUserId}.jpg")
        return if (targetFile.exists() && targetFile.length() > 0L) {
            targetFile.absolutePath
        } else null
    }

    /**
     * Gets the persistent local profile photo file Uri if it exists on disk.
     */
    fun getLocalProfilePhotoUri(context: Context, userId: String = ""): Uri? {
        val path = getLocalProfilePhotoPath(context, userId)
        return if (path != null) Uri.fromFile(File(path)) else null
    }

    /**
     * Deletes the persistent local profile photo file for the specified user.
     */
    fun deleteLocalProfilePhoto(context: Context, userId: String = ""): Boolean {
        return try {
            val safeUserId = if (userId.isNotBlank()) userId else "user"
            val targetFile = File(context.filesDir, "profile_photos/profile_${safeUserId}.jpg")
            if (targetFile.exists()) {
                targetFile.delete()
            } else true
        } catch (e: Exception) {
            Log.e(TAG, "deleteLocalProfilePhoto failed", e)
            false
        }
    }
}
