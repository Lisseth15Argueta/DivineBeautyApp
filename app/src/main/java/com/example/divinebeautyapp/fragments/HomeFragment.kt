package com.example.divinebeautyapp.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import androidx.navigation.fragment.findNavController
import com.example.divinebeautyapp.R
import com.example.divinebeautyapp.databinding.FragmentHomeBinding
import com.google.firebase.auth.FirebaseAuth

class HomeFragment : Fragment() {

    private lateinit var binding: FragmentHomeBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var navController: NavController

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()
        navController = findNavController()

        setupUI()
        setupBottomNavigation()
        setupClickListeners()
    }

    private fun setupUI() {
        val currentUser = auth.currentUser
        currentUser?.email?.let { email ->
            binding.welcomeText.text = "Bienvenido, ${email.substringBefore("@")}"
        }
    }

    private fun setupBottomNavigation() {
        val bottomNavigation = binding.bottomNavigation

        bottomNavigation.setOnNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> true
                R.id.navigation_catalog -> {
                    navController.navigate(R.id.catalogFragment)
                    true
                }
                R.id.navigation_promotions -> {
                    Toast.makeText(requireContext(), "Próximamente: Promociones", Toast.LENGTH_SHORT).show()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupClickListeners() {
        binding.logoutBtn.setOnClickListener {
            logoutUser()
        }

        binding.btnQuickCatalog.setOnClickListener {
            navController.navigate(R.id.catalogFragment)
        }

        binding.btnQuickPromotions.setOnClickListener {
            Toast.makeText(requireContext(), "Próximamente: Promociones", Toast.LENGTH_SHORT).show()
        }

        // ➤ Aquí funciona el botón de Reservas
        binding.btnReservas.setOnClickListener {
            navController.navigate(R.id.action_homeFragment_to_reservationFragment)
        }
    }

    private fun logoutUser() {
        auth.signOut()
        Toast.makeText(requireContext(), "Sesión cerrada", Toast.LENGTH_SHORT).show()
        navController.navigate(R.id.action_homeFragment_to_signInFragment)
    }

    companion object {
        @JvmStatic
        fun newInstance() = HomeFragment()
    }
}
