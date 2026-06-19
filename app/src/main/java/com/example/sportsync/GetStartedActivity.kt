package com.example.sportsync

import android.content.Intent
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.sportsync.databinding.ActivityGetStartedBinding

class GetStartedActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGetStartedBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGetStartedBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupTermsClickable()

        binding.getStartedBtn.setOnClickListener {
            if (binding.termsCheckBox.isChecked) {
                startActivity(Intent(this, RoleSelectionActivity::class.java))
            } else {
                Toast.makeText(this, "Please agree to the Terms and Conditions", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupTermsClickable() {
        val fullText = "I agree to the Terms and Conditions"
        val spannableString = SpannableString(fullText)
        
        val clickableSpan = object : ClickableSpan() {
            override fun onClick(widget: View) {
                showTermsDialog()
            }
        }

        val start = fullText.indexOf("Terms and Conditions")
        val end = start + "Terms and Conditions".length
        
        spannableString.setSpan(clickableSpan, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        
        binding.termsCheckBox.text = spannableString
        binding.termsCheckBox.movementMethod = LinkMovementMethod.getInstance()
    }

    private fun showTermsDialog() {
        val termsText = """
            1. Age Requirement: You must be 14 years or older to use this app.
            
            2. Responsible Use: You agree to use this app in a responsible and respectful manner. Any misuse may result in termination of your account.
            
            3. Location Services: This app uses location services to help you find nearby games and players. By accepting, you agree to allow us to access your location.
            
            4. Data Privacy: Your data is handled securely and only used for the app's core functionality.
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Terms and Conditions")
            .setMessage(termsText)
            .setPositiveButton("Accept") { dialog, _ ->
                binding.termsCheckBox.isChecked = true
                dialog.dismiss()
            }
            .setNegativeButton("Close") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
}
