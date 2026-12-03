package com.hybrid.demowallet.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.hybrid.demowallet.R
import com.hybrid.demowallet.databinding.ItemWalletAccountBinding
import com.hybrid.demowallet.domain.model.WalletAccount
import com.hybrid.demowallet.ui.common.CurrencyFormatter

class AccountAdapter(
    private val onAccountClick: (WalletAccount) -> Unit
) : ListAdapter<WalletAccount, AccountAdapter.AccountViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AccountViewHolder {
        val binding = ItemWalletAccountBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AccountViewHolder(binding, onAccountClick)
    }

    override fun onBindViewHolder(holder: AccountViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class AccountViewHolder(
        private val binding: ItemWalletAccountBinding,
        private val onAccountClick: (WalletAccount) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(account: WalletAccount) {
            val context = binding.root.context
            binding.tvAccountName.text = account.name
            binding.tvCurrencyBadge.text = account.currencyCode

            val formatted = CurrencyFormatter.formatBalance(account.balance, account.currencyCode)
            binding.tvAccountBalance.text = context.getString(
                R.string.transaction_balance_after_format,
                formatted
            )

            binding.root.setOnClickListener { onAccountClick(account) }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<WalletAccount>() {
        override fun areItemsTheSame(oldItem: WalletAccount, newItem: WalletAccount): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: WalletAccount, newItem: WalletAccount): Boolean =
            oldItem == newItem
    }
}