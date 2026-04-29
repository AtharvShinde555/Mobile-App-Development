package com.example.miniproject.ui.profile

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.miniproject.R
import com.example.miniproject.data.local.UserSession
import com.example.miniproject.databinding.FragmentProfileBinding
import com.example.miniproject.ui.viewmodel.QuizViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class ProfileFragment : Fragment(R.layout.fragment_profile), SensorEventListener {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: QuizViewModel by viewModels()
    private lateinit var userSession: UserSession
    private lateinit var auth: FirebaseAuth
    
    private lateinit var sensorManager: SensorManager
    private var lightSensor: Sensor? = null
    private var pressureSensor: Sensor? = null

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val imageUri: Uri? = result.data?.data
            if (imageUri != null) {
                // Persistent permission for URI across reboots
                requireContext().contentResolver.takePersistableUriPermission(
                    imageUri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                binding.profileImage.setImageURI(imageUri)
                binding.profileImage.clearColorFilter()
                lifecycleScope.launch {
                    userSession.saveProfileImage(imageUri.toString())
                    Toast.makeText(context, "Profile Picture Updated", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentProfileBinding.bind(view)
        userSession = UserSession(requireContext())
        auth = FirebaseAuth.getInstance()
        
        sensorManager = requireContext().getSystemService(Context.SENSOR_SERVICE) as SensorManager
        lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
        pressureSensor = sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE)

        lifecycleScope.launch {
            binding.usernameText.text = auth.currentUser?.displayName ?: userSession.getUsername()
            
            userSession.getProfileImage()?.let { uriString ->
                try {
                    binding.profileImage.setImageURI(Uri.parse(uriString))
                    binding.profileImage.clearColorFilter()
                } catch (e: Exception) {
                    binding.profileImage.setImageResource(android.R.drawable.ic_menu_camera)
                }
            }
        }

        viewModel.history.observe(viewLifecycleOwner) { results ->
            binding.quizzesCountText.text = results.size.toString()
            binding.totalScoreText.text = (viewModel.totalScore.value ?: 0).toString()
        }

        viewModel.loadHistory()

        binding.logoutButton.setOnClickListener {
            auth.signOut()
            lifecycleScope.launch {
                userSession.logout()
                findNavController().navigate(R.id.action_profileFragment_to_loginFragment)
            }
        }

        binding.profileImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
            }
            galleryLauncher.launch(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        lightSensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
        pressureSensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return
        when (event.sensor.type) {
            Sensor.TYPE_LIGHT -> {
                val lux = event.values[0]
                binding.lightSensorText.text = "Light Intensity: ${lux.toInt()} lx"
                if (lux < 20) binding.sensorCard.setCardBackgroundColor(0xFFE0E0E0.toInt())
                else binding.sensorCard.setCardBackgroundColor(0xFFFFFFFF.toInt())
            }
            Sensor.TYPE_PRESSURE -> {
                val hPa = event.values[0]
                binding.pressureSensorText.text = "Air Pressure: ${"%.2f".format(hPa)} hPa"
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
