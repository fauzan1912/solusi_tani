package com.example.solusitani

import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.media.ThumbnailUtils
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.solusitani.ml.Dataset
import org.tensorflow.lite.DataType
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.nio.ByteBuffer
import java.nio.ByteOrder


class MainActivity : AppCompatActivity() {
    lateinit var result: TextView
    lateinit var presentase: TextView
    lateinit var imageView: ImageView
    lateinit var clickHire: TextView
    lateinit var demoText: TextView
    lateinit var pictures: Button
    lateinit var buttonHelp: Button
    lateinit var bitmap: Bitmap
    var imageSize = 224


    @RequiresApi(Build.VERSION_CODES.M)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


        result = findViewById(R.id.result)
        presentase = findViewById(R.id.presentase)
        clickHire = findViewById(R.id.clickHere)
        demoText = findViewById(R.id.demoText)
        imageView = findViewById(R.id.imageView)
        pictures = findViewById(R.id.button)
        buttonHelp = findViewById(R.id.button_help)

        demoText.visibility = View.VISIBLE
        clickHire.visibility = View.GONE;
        result.visibility = View.GONE
        presentase.visibility = View.GONE

        pictures.setOnClickListener {
            //Jalankan kamera jika kami memiliki izin
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.CAMERA)== PackageManager.PERMISSION_GRANTED){
                val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                startActivityForResult(cameraIntent, 1)
            }else {
                requestPermissions(arrayOf(android.Manifest.permission.CAMERA), 100)
            }
        }

        //Berpindah ke halaman bantuan
        buttonHelp.setOnClickListener {
            startActivity(
                Intent(this@MainActivity, HelpActivity::class.java))
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        var image = data!!.extras!!["data"] as Bitmap?
        val dimension = Math.min(image!!.width, image.height)
        image = ThumbnailUtils.extractThumbnail(image, dimension, dimension)
        imageView.setImageBitmap(image)

        demoText.setVisibility(View.GONE)
        clickHire.setVisibility(View.VISIBLE)
        result.visibility = View.VISIBLE
        presentase.visibility = View.VISIBLE

        image = Bitmap.createScaledBitmap (image, imageSize, imageSize, false)
        classifyImage(image)
        super.onActivityResult(requestCode, resultCode, data)

    }

     private fun classifyImage(image : Bitmap){

        // Inisialisasi tensorflow model
        val model = Dataset.newInstance(this)

        // Membuat masukan untuk referensi
        val inputFeature0 = TensorBuffer.createFixedSize(intArrayOf(1, 224, 224, 3), DataType.FLOAT32)
        val byteBuffer = ByteBuffer.allocateDirect(4 * imageSize * imageSize * 3)
         byteBuffer.order(ByteOrder.nativeOrder())
        val intValues = IntArray(imageSize * imageSize)
        image!!.getPixels(intValues, 0, image.width, 0, 0, image.width, image.height)


        var pixel = 0
        for (i in 0 until imageSize) {
            for (j in 0 until  imageSize) {
                val `val` = intValues[pixel++] // RGB
                byteBuffer.putFloat((`val` shr 16 and 0xFF) * (1f / 255f))
                byteBuffer.putFloat((`val` shr 8 and 0xFF) * (1f / 255f))
                byteBuffer.putFloat((`val` and 0xFF) * (1f / 255f))
            }
        }
        inputFeature0.loadBuffer(byteBuffer)

        // Menjalankan inferensi model dan mendapatkan hasil.
        val outputs = model.process(inputFeature0)
        val outputFeature0 = outputs.outputFeature0AsTensorBuffer

        val confidences = outputFeature0.floatArray
        var maxPos = 0
        var maxConfidence = 0f
        for (i in confidences.indices) {
            if (confidences[i] > maxConfidence) {
                maxConfidence = confidences[i]
                maxPos = i
            }
        }
        val classes = arrayOf(
            "Bintik daun jagung", "Bulai", "Busuk pelepah jagung",
            "hawar daun jagung", "Karat Daun Jagung", "Hawar Bakteri pada padi",
            "Wereng coklat", "Busuk pelepah padi", "Blast", "Bercak coklat pada padi"
        )
         result.text = classes[maxPos]

         // menampilkan presentase keakuratan
         val persen = maxConfidence * 100
         val formatPersen = String.format("%.2f", persen)
         presentase.text = "Tingkat Akurasi $formatPersen%"

         // berpindah ke halaman detail activity dan mengirimkan text hasil deteksi
         result.setOnClickListener {
             startActivity(
                 Intent(
                     Intent(applicationContext, DetailActivity::class.java)
                         .putExtra("nama",result.text)
                 )
             )
         }


    // Releases model resources if no longer used.
        model.close()
    }

}