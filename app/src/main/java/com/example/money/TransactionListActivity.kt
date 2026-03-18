package com.example.money

import android.os.Bundle
import android.text.format.DateUtils
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.money.data.Transaction
import com.example.money.data.TransactionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TransactionListActivity : ComponentActivity() {
    private lateinit var tvTotal: TextView
    private lateinit var recycler: RecyclerView
    private val adapter = TxnAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_transaction_list)

        tvTotal = findViewById(R.id.tvTotal)
        recycler = findViewById(R.id.recycler)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        val repo = TransactionRepository(this)

        lifecycleScope.launch {
            repo.observeLast24h().collectLatest { txns ->
                adapter.submitList(txns)
                val total = withContext(Dispatchers.Default) { txns.sumOf { it.amount } }
                tvTotal.text = formatRupees(total)
            }
        }
    }

    private fun formatRupees(amount: Double): String {
        val rounded = kotlin.math.round(amount).toLong()
        val formatted = java.text.NumberFormat.getIntegerInstance(java.util.Locale("en", "IN"))
            .format(rounded)
        return "₹$formatted"
    }

    private class TxnAdapter : ListAdapter<Transaction, TxnVH>(DIFF) {
        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): TxnVH {
            val v = android.view.LayoutInflater.from(parent.context)
                .inflate(R.layout.item_transaction, parent, false)
            return TxnVH(v)
        }

        override fun onBindViewHolder(holder: TxnVH, position: Int) {
            holder.bind(getItem(position))
        }

        companion object {
            private val DIFF = object : DiffUtil.ItemCallback<Transaction>() {
                override fun areItemsTheSame(oldItem: Transaction, newItem: Transaction) =
                    oldItem.smsId == newItem.smsId

                override fun areContentsTheSame(oldItem: Transaction, newItem: Transaction) =
                    oldItem == newItem
            }
        }
    }

    private class TxnVH(itemView: android.view.View) : RecyclerView.ViewHolder(itemView) {
        private val tvBank: TextView = itemView.findViewById(R.id.tvBank)
        private val tvTime: TextView = itemView.findViewById(R.id.tvTime)
        private val tvAmount: TextView = itemView.findViewById(R.id.tvAmount)

        fun bind(t: Transaction) {
            tvBank.text = t.bank
            tvAmount.text = formatRupees(t.amount)
            tvTime.text = DateUtils.getRelativeTimeSpanString(
                t.timestamp,
                System.currentTimeMillis(),
                DateUtils.MINUTE_IN_MILLIS,
                DateUtils.FORMAT_ABBREV_RELATIVE,
            )
        }

        private fun formatRupees(amount: Double): String {
            val rounded = kotlin.math.round(amount).toLong()
            val formatted = java.text.NumberFormat.getIntegerInstance(java.util.Locale("en", "IN"))
                .format(rounded)
            return "₹$formatted"
        }
    }
}

