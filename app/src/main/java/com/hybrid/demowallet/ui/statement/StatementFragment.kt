package com.hybrid.demowallet.ui.statement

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
import androidx.recyclerview.widget.LinearLayoutManager
import com.hybrid.demowallet.WalletApp
import com.hybrid.demowallet.databinding.FragmentStatementBinding
import com.hybrid.demowallet.domain.model.WalletAccount
import com.hybrid.demowallet.ui.common.CurrencyFormatter
import com.hybrid.demowallet.ui.common.WalletViewModelFactory
import com.hybrid.demowallet.ui.common.state.StatementUiState
import kotlinx.coroutines.launch

class StatementFragment : Fragment() {

    private var _binding: FragmentStatementBinding? = null
    private val binding get() = _binding!!

    private val viewModel: StatementViewModel by viewModels {
        val accountId = requireArguments().getString("accountId")
        WalletViewModelFactory(
            app = requireActivity().application as WalletApp,
            accountId = accountId
        )
    }

    private val transactionAdapter = TransactionAdapter()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStatementBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        binding.rvTransactions.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = transactionAdapter
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.progressBar.isVisible = state is StatementUiState.Loading
                    binding.cardHeader.isVisible =
                        state is StatementUiState.Success || state is StatementUiState.Empty
                    binding.rvTransactions.isVisible = state is StatementUiState.Success
                    binding.tvEmptyStatement.isVisible = state is StatementUiState.Empty
                    binding.tvErrorStatement.isVisible = state is StatementUiState.Error

                    when (state) {
                        is StatementUiState.Success -> {
                            bindHeader(state.account)
                            transactionAdapter.submitTransactions(
                                transactions = state.transactions,
                                accountCurrencyCode = state.account.currencyCode
                            )
                        }
                        is StatementUiState.Empty -> bindHeader(state.account)
                        is StatementUiState.Error -> binding.tvErrorStatement.text = state.message
                        StatementUiState.Loading -> Unit
                    }
                }
            }
        }
    }

    private fun bindHeader(account: WalletAccount) {
        binding.tvAccountName.text = account.name
        val formattedBalance = CurrencyFormatter.formatBalance(account.balance, account.currencyCode)
        binding.tvCurrentBalance.text = getString(
            com.hybrid.demowallet.R.string.account_balance_format,
            formattedBalance
        )
    }

    override fun onDestroyView() {
        binding.rvTransactions.adapter = null
        super.onDestroyView()
        _binding = null
    }
}
