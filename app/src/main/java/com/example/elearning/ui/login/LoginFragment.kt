package com.example.elearning.ui.login

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.elearning.R
import com.example.elearning.data.PortalRepositoryProvider
import com.example.elearning.databinding.FragmentLoginBinding
import com.google.android.material.snackbar.Snackbar

class LoginFragment : Fragment(R.layout.fragment_login) {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val repository = PortalRepositoryProvider.repository

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentLoginBinding.bind(view)

        binding.loginButton.setOnClickListener {
            val studentName = binding.usernameInput.text?.toString().orEmpty().trim()
            val examCode = binding.passwordInput.text?.toString().orEmpty().trim()
            binding.loginButton.isEnabled = false

            Thread {
                val result = repository.startExamSession(
                    studentName = studentName,
                    examCode = examCode,
                )

                activity?.runOnUiThread {
                    val currentBinding = _binding ?: return@runOnUiThread
                    currentBinding.loginButton.isEnabled = true
                    if (result.success) {
                        findNavController().navigate(R.id.action_loginFragment_to_portalFragment)
                    } else {
                        Snackbar.make(currentBinding.root, result.message, Snackbar.LENGTH_SHORT).show()
                    }
                }
            }
                .start()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
