package com.studiholic

import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.appcompat.app.AppCompatActivity
import com.studiholic.databinding.ActivityAboutBinding

// =================================================================================================
// ABOUT ACTIVITY
// Displays information about the app.
// Includes a simple logo animation as requested.
// =================================================================================================

class AboutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAboutBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAboutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ANIMATION LOGIC
        // We use ObjectAnimator to rotate the logo.
        // It rotates the 'logoImage' view around its Y axis (3D flip effect) or simply rotates it.
        
        // Let's do a Scale pulsing effect + Rotation for a "catchy" feel.
        
        // 1. Rotation (0 to 360 degrees)
        val rotation = ObjectAnimator.ofFloat(binding.logoImage, "rotation", 0f, 360f)
        rotation.duration = 2000 // 2 seconds
        rotation.interpolator = AccelerateDecelerateInterpolator() // Smooth start/end
        
        // 2. Scale X (1.0 to 1.2)
        val scaleX = ObjectAnimator.ofFloat(binding.logoImage, "scaleX", 1.0f, 1.2f, 1.0f)
        scaleX.duration = 2000
        
        // 3. Scale Y (1.0 to 1.2)
        val scaleY = ObjectAnimator.ofFloat(binding.logoImage, "scaleY", 1.0f, 1.2f, 1.0f)
        scaleY.duration = 2000

        // Start animations
        rotation.start()
        scaleX.start()
        scaleY.start()
    }
}
