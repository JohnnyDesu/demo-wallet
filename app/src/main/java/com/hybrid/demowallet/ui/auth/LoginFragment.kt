package com.hybrid.demowallet.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.hybrid.demowallet.R
import com.hybrid.demowallet.WalletApp
import com.hybrid.demowallet.databinding.FragmentLoginBinding
import com.hybrid.demowallet.ui.common.state.AuthUiState
import com.hybrid.demowallet.ui.common.WalletViewModelFactory
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModels {
        WalletViewModelFactory(requireActivity().application as WalletApp)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnLogin.setOnClickListener {
            val username = binding.etUsername.text?.toString().orEmpty()
            val password = binding.etPassword.text?.toString().orEmpty()
            viewModel.login(username, password)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    val isLoading = state is AuthUiState.Loading
                    binding.progressBar.isVisible = isLoading
                    binding.btnLogin.isEnabled = !isLoading
                    binding.etUsername.isEnabled = !isLoading
                    binding.etPassword.isEnabled = !isLoading
                    binding.tvError.isVisible = state is AuthUiState.Error

                    when (state) {
                        is AuthUiState.Error -> binding.tvError.text = state.message
                        is AuthUiState.Authenticated -> {
                            // Clear password input buffer before leaving screen
                            binding.etPassword.text?.clear()
                            if (findNavController().currentDestination?.id == R.id.loginFragment) {
                                findNavController().navigate(R.id.action_loginFragment_to_dashboardFragment)
                            }
                        }
                        else -> Unit
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
