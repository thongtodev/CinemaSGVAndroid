package vn.edu.tdc.cinemasgv.Adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import vn.edu.tdc.cinemasgv.databinding.ItemCardAccountBinding
import vn.edu.tdc.cinemasgv.databinding.ItemSgvStoreThuonghieuBinding

class AdapterCardAccount(private val context: Context, private val list: ArrayList<String>) :
    RecyclerView.Adapter<AdapterCardAccount.ViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding =
            ItemCardAccountBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        holder.pos = position
        holder.binding.tvCardAccount.setText(list[position])
    }


    override fun getItemCount(): Int {
        return list.count()
    }

    inner class ViewHolder(val binding: ItemCardAccountBinding) :
        RecyclerView.ViewHolder(binding.root) {
        var pos: Int = 0
    }
}