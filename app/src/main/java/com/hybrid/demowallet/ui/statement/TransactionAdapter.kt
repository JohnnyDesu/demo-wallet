package com.hybrid.demowallet.ui.statement

import android.graphics.Color
import android.os.Build
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.hybrid.demowallet.R
import com.hybrid.demowallet.databinding.ItemTransactionBinding
import com.hybrid.demowallet.domain.model.Transaction
import com.hybrid.demowallet.domain.model.TransactionType
import com.hybrid.demowallet.ui.common.CurrencyFormatter
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class TransactionAdapter :
    ListAdapter<Transaction, TransactionAdapter.TransactionViewHolder>(DiffCallback) {

    private var currencyCode: String = "USD"

    fun submitTransactions(transactions: List<Transaction>, accountCurrencyCode: String) {
        val currencyChanged = currencyCode != accountCurrencyCode
        currencyCode = accountCurrencyCode
        submitList(transactions) {
            if (currencyChanged && itemCount > 0) {
                notifyItemRangeChanged(0, itemCount)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val binding = ItemTransactionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TransactionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        holder.bind(getItem(position), currencyCode)
    }

    class TransactionViewHolder(
        private val binding: ItemTransactionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Transaction, currencyCode: String) {
            val context = binding.root.context

            binding.tvDate.text = DATE_FORMATTER.format(
                Instant.ofEpochMilli(item.timestampMillis).atZone(ZoneId.systemDefault())
            )
            binding.tvType.text = item.type.name
            binding.tvDescription.text = item.description

            binding.tvAmount.text = CurrencyFormatter.formatSignedAmount(
                amount = item.amount,
                currencyCode = currencyCode,
                type = item.type
            )

            val colorRes = when (item.type) {
                TransactionType.DEPOSIT -> R.color.transaction_deposit
                TransactionType.PAYMENT -> R.color.transaction_payment
            }
            binding.tvAmount.setTextColor(ContextCompat.getColor(context, colorRes))

            val formattedBalanceAfter = CurrencyFormatter.formatBalance(
                amount = item.balanceAfter,
                currencyCode = currencyCode
            )
            binding.tvBalanceAfter.text = context.getString(
                R.string.transaction_balance_after_format,
                formattedBalanceAfter
            )
        }

        companion object {
            private val DATE_FORMATTER =
                DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.US)
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<Transaction>() {
        override fun areItemsTheSame(oldItem: Transaction, newItem: Transaction): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Transaction, newItem: Transaction): Boolean =
            oldItem == newItem
    }
}
