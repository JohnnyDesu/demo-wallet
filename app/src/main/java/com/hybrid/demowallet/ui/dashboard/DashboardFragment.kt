package com.hybrid.demowallet.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.hybrid.demowallet.R
import com.hybrid.demowallet.WalletApp
import com.hybrid.demowallet.databinding.FragmentDashboardBinding
import com.hybrid.demowallet.ui.common.WalletViewModelFactory
import com.hybrid.demowallet.ui.common.state.DashboardUiState
import kotlinx.coroutines.launch

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DashboardViewModel by viewModels {
        WalletViewModelFactory(requireActivity().application as WalletApp)
    }

    private val accountAdapter = AccountAdapter { selectedAccount ->
        val args = bundleOf("accountId" to selectedAccount.id)
        findNavController().navigate(R.id.action_dashboardFragment_to_statementFragment, args)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvAccounts.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = accountAdapter
        }

        binding.btnLogout.setOnClickListener { viewModel.logout() }
        binding.btnRetry.setOnClickListener { viewModel.loadAccounts() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        binding.progressBar.isVisible = state is DashboardUiState.Loading
                        binding.rvAccounts.isVisible = state is DashboardUiState.Success
                        binding.tvEmptyState.isVisible = state is DashboardUiState.Empty
                        binding.layoutError.isVisible = state is DashboardUiState.Error

                        when (state) {
                            is DashboardUiState.Success -> accountAdapter.submitList(state.accounts)
                            is DashboardUiState.Error -> binding.tvErrorMessage.text = state.message
                            else -> Unit
                        }
                    }
                }

                launch {
                    viewModel.loggedOutEvent.collect {
                        if (findNavController().currentDestination?.id == R.id.dashboardFragment) {
                            findNavController().navigate(R.id.action_dashboardFragment_to_loginFragment)
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        binding.rvAccounts.adapter = null
        super.onDestroyView()
        _binding = null
    }
}
