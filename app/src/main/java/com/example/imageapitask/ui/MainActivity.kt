package com.example.imageapitask.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.example.imageapitask.R
import com.example.imageapitask.api.Constants
import com.example.imageapitask.api.RetrofitClient
import com.example.imageapitask.databinding.ActivityMainBinding
import com.example.imageapitask.ext.bitmapToByteArray
import com.example.imageapitask.ext.convertBitmapToUri
import com.example.imageapitask.ext.getRealPathFromURI
import com.example.imageapitask.ext.hide
import com.example.imageapitask.ext.invisible
import com.example.imageapitask.ext.openWebsite
import com.example.imageapitask.ext.show
import com.example.imageapitask.ext.showToast
import com.example.imageapitask.response.UploadResponse
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.Response
import java.io.File
import java.io.IOException

class MainActivity : AppCompatActivity() {
    private var imageFilePath: String? = ""
    private lateinit var globalByteArray: ByteArray
    private val binding: ActivityMainBinding by lazy {
        ActivityMainBinding.inflate(layoutInflater)
    }

    private val cameraPermission = Manifest.permission.CAMERA
    private val storagePermission = Manifest.permission.READ_EXTERNAL_STORAGE

    private var selectedImageUri: Uri? = null
    private val cameraRequestCode = 123
    private val storageRequestCode = 1
    private var isImagePicked = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        with(binding) {
            if (ContextCompat.checkSelfPermission(
                    this@MainActivity,
                    Manifest.permission.READ_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this@MainActivity,
                    arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE),
                    storageRequestCode
                )
            } else {
                // Permission already granted, you can access external storage here
                // continue...
            }

            image.setOnClickListener {
                showImageChooser()
            }

            btnUpload.setOnClickListener {
                if (!isImagePicked) {
                    showToast("Please select image first !")
                    return@setOnClickListener
                }

                val file = File(imageFilePath.toString())


                val requestFile = RequestBody.create(MediaType.parse("multipart/form-data"), file)
                val filePart = MultipartBody.Part.createFormData(Constants.fileKey, file.name, requestFile)
                val call = RetrofitClient.getInstance()?.getMyApi()?.uploadFile(filePart)
                call?.enqueue(object : Callback, retrofit2.Callback<UploadResponse> {
                    override fun onFailure(call: Call, e: IOException) {
                        // okhttp3 onFailure
                    }

                    override fun onResponse(call: Call, response: Response) {
                        // okhttp3 response
                    }

                    override fun onFailure(call: retrofit2.Call<UploadResponse>, t: Throwable) {
                        // retrofit2 onFailure
                        t.printStackTrace()
                        runOnUiThread {
                            showToast("Error: ${t.message}")
                            Log.e("Main", "onFailure: ${t.message}")
                        }
                    }

                    override fun onResponse(
                        call: retrofit2.Call<UploadResponse>,
                        response: retrofit2.Response<UploadResponse>
                    ) {
                        // retrofit2 response
                        if (response.isSuccessful) {
                            // File uploaded successfully, handle the response here
                            runOnUiThread {
                                binding.apply {
                                    image.setImageResource(R.drawable.upload_placeholder)
                                    isImagePicked = false

                                    cardResponse.show()
                                    layoutIcons.show()
                                    tvResponse.show()
                                    tvResponse.text =
                                        "Response:\ncode: " + response.code().toString() + "\nmessage: " + response.message()

//                        val slideUP =
//                            AnimationUtils.loadAnimation(this@MainActivity, R.anim.slide_up)
//                        cardResponse.startAnimation(slideUP)
                                }
                            }
                        } else {
                            runOnUiThread {
                                showToast("Error ${response.code()}: " + response.message())
                            }
                        }

                    }
                })

//                lifecycleScope.launch(Dispatchers.IO) {
//                    uploadFile(file)
//                }
            }

            tvDismiss.setOnClickListener {
                layoutIcons.hide()
                cardResponse.hide()

//                val slideDown = AnimationUtils.loadAnimation(this@MainActivity, R.anim.slide_down)
//                cardResponse.startAnimation(slideDown)

//                slideDown.setAnimationListener(object : Animation.AnimationListener {
//                    override fun onAnimationStart(animation: Animation?) {
//                    }
//
//                    override fun onAnimationEnd(animation: Animation?) {
//                        cardResponse.hide()
//                    }
//
//                    override fun onAnimationRepeat(animation: Animation?) {
//
//                    }
//                })
            }

            icw3.setOnClickListener {
                openWebsite("https://www.w3schools.com/")
            }

            icFB.setOnClickListener {
                openWebsite("https://www.facebook.com/")
            }

            icWA.setOnClickListener {
                openWebsite("https://web.whatsapp.com/")
            }
        }
    }

    private
    fun showImageChooser() {
        val permissionCamera = ContextCompat.checkSelfPermission(this, cameraPermission)
        val permissionStorage = ContextCompat.checkSelfPermission(this, storagePermission)

        if (permissionCamera == PackageManager.PERMISSION_GRANTED && permissionStorage == PackageManager.PERMISSION_GRANTED) {
            val options = arrayOf<CharSequence>("Take Photo", "Choose from Gallery", "Cancel")
            val builder = android.app.AlertDialog.Builder(this)
            builder.setTitle("Choose an option")
            builder.setItems(options) { _, item ->
                when {
                    options[item] == "Take Photo" -> captureImage()
                    options[item] == "Choose from Gallery" -> pickImage()
                    options[item] == "Cancel" -> builder.setCancelable(true)
                }
            }
            builder.show()
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(cameraPermission, storagePermission),
                cameraRequestCode
            )
        }
    }

    private
    fun pickImage() {
        val galleryIntent = Intent(Intent.ACTION_PICK)
        galleryIntent.type = "image/*"
        galleryLauncher.launch(galleryIntent)
    }

    private
    fun captureImage() {
        val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        imageCaptureLauncher.launch(takePictureIntent)
    }

    private
    fun setImageAndGetByteData(bitmap: Bitmap): ByteArray {
        binding.image.setImageBitmap(bitmap)
        binding.btnUpload.visibility = View.VISIBLE
        val byteArray = bitmapToByteArray(bitmap)
        Log.e("Main", "array: ${byteArray.asList()}")
        isImagePicked = true
        return byteArray
    }

    private
    val galleryLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val intent = result.data
                if (intent != null) {
                    selectedImageUri = intent.data
                    val bitmap =
                        BitmapFactory.decodeStream(contentResolver.openInputStream(selectedImageUri!!))
                    globalByteArray = setImageAndGetByteData(bitmap)
                    imageFilePath = getRealPathFromURI(this, selectedImageUri)
                    resetResponseText()
                }
            }
        }

    private
    fun resetResponseText() {
        binding.tvResponse.text = ""
        binding.tvResponse.invisible()
    }

    private
    val imageCaptureLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val imageBitmap = result.data?.extras?.get("data") as? Bitmap
                if (imageBitmap != null) {
                    globalByteArray = setImageAndGetByteData(imageBitmap)
                    Log.e("Main", "array: ${globalByteArray.asList()}")

                    selectedImageUri = convertBitmapToUri(this, imageBitmap)?.toUri()
                    imageFilePath = getRealPathFromURI(this, selectedImageUri)
                    resetResponseText()
                }
            }
        }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            cameraRequestCode -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED && grantResults[1] == PackageManager.PERMISSION_GRANTED) {
                    showImageChooser()
                } else {
                    showToast("Permissions denied")
                }
                return
            }

            storageRequestCode -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    showImageChooser()
                } else {
                    showToast("Storage Permissions denied")
                }
                return
            }
        }
    }
}