package com.example.sportsync

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.sportsync.databinding.ActivityCreateProfileBinding
import de.hdodenhof.circleimageview.CircleImageView

class CreateProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateProfileBinding
    private var selectedImageUri: Uri? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            binding.profileImage.setImageURI(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Set click listeners for profile image and camera icon to pick an image
        binding.profileImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        binding.cameraIcon.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        binding.saveProfileButton.setOnClickListener {
            val bio = binding.bioEditText.text.toString().trim()
            val favoriteSport = binding.favoriteSportEditText.text.toString().trim()
            val skillLevel = binding.skillLevelEditText.text.toString().trim()

            var isValid = true

            if (favoriteSport.isEmpty()) {
                binding.favoriteSportInputLayout.error = getString(R.string.error_favorite_sport_empty)
                isValid = false
            } else {
                binding.favoriteSportInputLayout.error = null
            }

            if (skillLevel.isEmpty()) {
                binding.skillLevelInputLayout.error = getString(R.string.error_skill_level_empty)
                isValid = false
            } else {
                binding.skillLevelInputLayout.error = null
            }

            if (isValid) {
                val resultIntent = Intent()
                resultIntent.putExtra("NEW_BIO", bio)
                resultIntent.putExtra("NEW_FAVORITE_SPORT", favoriteSport)
                resultIntent.putExtra("NEW_SKILL_LEVEL", skillLevel)
                selectedImageUri?.let {
                    resultIntent.putExtra("NEW_IMAGE_URI", it.toString())
                }
                setResult(Activity.RESULT_OK, resultIntent)
                Toast.makeText(this, getString(R.string.profile_saved_successfully), Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}
