package com.smamove.rentmate.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Base64
import android.util.Log
import android.media.ExifInterface
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import kotlin.math.max

object ImageHelper {
    private const val TAG = "ImageHelper"
    private const val MAX_DIMENSION = 1200
    private const val JPEG_QUALITY = 85

    suspend fun uriToBase64(context: Context, uri: Uri): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
                if (inputStream == null) {
                    return@withContext Result.failure(Exception("Unable to open image stream."))
                }

                // Decode bounds first
                val options = BitmapFactory.Options().apply {
                    inJustDecodeBounds = true
                }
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

                // Decode actual bitmap with downsample
                val secondStream: InputStream? = context.contentResolver.openInputStream(uri)
                val decodeOptions = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                }
                val rawBitmap = BitmapFactory.decodeStream(secondStream, null, decodeOptions)
                secondStream?.close()

                if (rawBitmap == null) {
                    return@withContext Result.failure(Exception("Failed to decode image bitmap."))
                }

                // Handle EXIF orientation rotation if needed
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

                // Compress to JPEG byte array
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

    suspend fun saveCachedProfileImage(context: Context, uri: Uri): Result<File> {
        return withContext(Dispatchers.IO) {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                    ?: return@withContext Result.failure(Exception("Unable to read image."))
                val cacheDir = File(context.filesDir, "profiles").apply { if (!exists()) mkdirs() }
                val targetFile = File(cacheDir, "current_profile.jpg")
                val outputStream = FileOutputStream(targetFile)
                inputStream.copyTo(outputStream)
                inputStream.close()
                outputStream.close()
                Result.success(targetFile)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    fun uriToMultipart(context: Context, uri: Uri, partName: String = "photo"): MultipartBody.Part? {
        return try {
            val contentResolver = context.contentResolver
            val mimeType = contentResolver.getType(uri) ?: "image/jpeg"
            val inputStream = contentResolver.openInputStream(uri) ?: return null
            val bytes = inputStream.readBytes()
            inputStream.close()

            val ext = when {
                mimeType.contains("png") -> "png"
                mimeType.contains("webp") -> "webp"
                else -> "jpg"
            }
            val filename = "profile_${System.currentTimeMillis()}.$ext"
            val requestBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
            MultipartBody.Part.createFormData(partName, filename, requestBody)
        } catch (e: Exception) {
            Log.e(TAG, "uriToMultipart error", e)
            null
        }
    }
}
