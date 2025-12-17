package com.studiholic

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.studiholic.databinding.ActivityMainBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

// =================================================================================================
// STUDIHOLIC MAIN ACTIVITY
// "Simplify Summarize Succeed"
//
// This is the entry point of the application.
// Connects to the Python Backend to perform Summarization and Explanation.
// =================================================================================================

class MainActivity : AppCompatActivity() {

    // ViewBinding allows us to access UI elements (like buttons) without 'findViewById'.
    // It creates a direct reference to the views in 'activity_main.xml'.
    private lateinit var binding: ActivityMainBinding

    // RETROFIT SETUP
    // Retrofit is a library used to make HTTP requests easily.
    //
    // IMPORTANT: HOST CONFIGURATION
    // 1. Android Emulator: Use "http://10.0.2.2:5000/" (Refers to host PC localhost)
    // 2. Physical Device: Use "http://<YOUR_PC_IP>:5000/" (e.g. "http://192.168.1.5:5000/")
    //    - Ensure both Phone and PC are on the SAME Wi-Fi.
    companion object {
        private const val BASE_URL = "http://10.0.2.2:5000/"
    }

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL) 
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    // Create the API service from the Interface defined below
    private val apiService = retrofit.create(StudiholicApi::class.java)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Inflate the layout using ViewBinding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup Button Listeners
        
        // 1. Summarize Button
        binding.btnSummarize.setOnClickListener {
            val text = binding.etInput.text.toString()
            if (text.isNotEmpty()) {
                performAction(text, isExplanation = false)
            } else {
                Toast.makeText(this, "Please enter some text first", Toast.LENGTH_SHORT).show()
            }
        }

        // 2. Explain Button
        binding.btnExplain.setOnClickListener {
            val text = binding.etInput.text.toString()
            if (text.isNotEmpty()) {
                performAction(text, isExplanation = true)
            } else {
                Toast.makeText(this, "Please enter some text first", Toast.LENGTH_SHORT).show()
            }
        }

        // 3. About Button (Menu)
        binding.btnAbout.setOnClickListener {
            // Navigate to AboutActivity
            startActivity(Intent(this, AboutActivity::class.java))
        }
    }

    /**
     * Core function to handle network requests.
     * Uses Kotlin Coroutines to perform network operations on a background thread (Dispatchers.IO)
     * effectively preventing the app from freezing.
     */
    private fun performAction(text: String, isExplanation: Boolean) {
        showLoading(true)
        
        // Coroutine Scope: simple scope for Main thread operations, launching IO work
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = if (isExplanation) {
                    apiService.explain(text)
                } else {
                    apiService.summarize(text)
                }

                // Switch back to Main Thread to update UI
                withContext(Dispatchers.Main) {
                    showLoading(false)
                    if (response.isSuccessful && response.body() != null) {
                        val result = response.body()!!
                        
                        // Display the result
                        binding.tvResult.text = result.result
                        
                        // Keep the UI feedback clear
                        Toast.makeText(this@MainActivity, 
                            if(isExplanation) "Explained!" else "Summarized!", 
                            Toast.LENGTH_SHORT).show()
                    } else {
                        binding.tvResult.text = "Error: ${response.code()}"
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    showLoading(false)
                    binding.tvResult.text = "Connection Error: ${e.message}\nEnsure Python server is running!"
                }
            }
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.btnSummarize.isEnabled = !isLoading
        binding.btnExplain.isEnabled = !isLoading
    }
}

// =================================================================================================
// RETROFIT API INTERFACE
// Defines the endpoints we can call on our Python Backend.
// =================================================================================================

interface StudiholicApi {
    
    // Calls @app.route('/summarize') on Python
    @FormUrlEncoded
    @POST("summarize")
    suspend fun summarize(@Field("text") text: String): retrofit2.Response<ApiResponse>

    // Calls @app.route('/explain') on Python
    @FormUrlEncoded
    @POST("explain")
    suspend fun explain(@Field("text") text: String): retrofit2.Response<ApiResponse>
}

// Data Class to parse the JSON response
data class ApiResponse(
    val status: String,
    val type: String,
    val result: String
)
