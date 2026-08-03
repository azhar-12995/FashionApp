package com.example.imageapitask.ext

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.webkit.MimeTypeMap
import android.widget.Toast
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun Context.showToast(msg: String, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(this, msg, duration).show()
}

fun Activity.hideKeyboard() {
    hideKeyboard(currentFocus ?: View(this))
}

fun Context.hideKeyboard(view: View) {
    val inputMethodManager = getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
    inputMethodManager.hideSoftInputFromWindow(view.windowToken, 0)
}

fun View.hide() {
    this.visibility = View.GONE
}

fun View.show() {
    this.visibility = View.VISIBLE
}

fun View.invisible() {
    this.visibility = View.INVISIBLE
}

fun bitmapToByteArray(bitmap: Bitmap): ByteArray {
    val byteArrayOutputStream = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream)
    return byteArrayOutputStream.toByteArray()
}

fun getRealPathFromURI(context: Context, uri: Uri?): String? {
    val projection = arrayOf(MediaStore.Images.Media.DATA)
    val cursor = uri?.let { context.contentResolver.query(it, projection, null, null, null) }
    val columnIndex = cursor?.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)

    return if (cursor != null && columnIndex != null) {
        cursor.moveToFirst()
        val filePath = cursor.getString(columnIndex)
        cursor.close()
        filePath
    } else {
        // If the cursor or columnIndex is null, return null or handle the error accordingly.
        null
    }
}

@SuppressLint("QueryPermissionsNeeded")
fun Context.openWebsite(url: String) {
    val webpage: Uri = Uri.parse(url)
    val intent = Intent(Intent.ACTION_VIEW, webpage)
    startActivity(intent)
}

fun convertBitmapToUri(context: Context, bitmap: Bitmap): String? {
    var imageUri: String? = null

    try {
        // Generate a unique filename
        val timeStamp = System.currentTimeMillis()
        val imageFileName = "JPEG_${timeStamp}."

        // Get the content resolver and the file extension
        val contentResolver = context.contentResolver
        val mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension("jpg")

        // Create a new ContentValues object and put the values in it
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, imageFileName)
            put(MediaStore.Images.Media.MIME_TYPE, mimeType)
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures")
        }

        // Create a new URI for saving the image
        val imageCollection =
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val imageUriResult = contentResolver.insert(imageCollection, values)

        // Open an output stream and save the bitmap to the URI
        val outputStream: OutputStream? = contentResolver.openOutputStream(imageUriResult!!)
        if (outputStream != null) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream)
            outputStream.close()
        }

        // Get the string representation of the URI
        imageUri = imageUriResult.toString()
    } catch (e: IOException) {
        e.printStackTrace()
    }

    return imageUri
}
