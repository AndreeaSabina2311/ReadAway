package com.example.readaway.data.cloud

import android.content.Context
import android.net.Uri
import com.cloudinary.Cloudinary
import com.cloudinary.utils.ObjectUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object CloudinaryManager {
    private val cloudinary = Cloudinary(
        ObjectUtils.asMap(
            "cloud_name", "ihoayypw",
            "api_key", "925295113159122",
            "api_secret", "Ri4GslP9HgAt5nBFvrI1CMnK8Ao"
        )
    )

    suspend fun uploadImage(context: Context, imageUri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            // Transformam URI-ul intr-un fisier temporar pentru a-l urca pe Cloudinary
            val inputStream = context.contentResolver.openInputStream(imageUri) ?: return@withContext null
            val tempFile = File.createTempFile("upload", ".jpg", context.cacheDir)
            val outputStream = FileOutputStream(tempFile)

            inputStream.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }

            // Urcam fisierul folosind optiuni standard, in folderul 'readaway_profiles'
            val uploadResult = cloudinary.uploader().upload(
                tempFile,
                ObjectUtils.asMap("folder", "readaway_profiles")
            )

            // Dupa ce s-a incarcat, stergem fisierul temporar de pe telefon
            tempFile.delete()

            // Returnam link-ul securizat al imaginii de pe internet
            uploadResult["secure_url"] as? String
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
