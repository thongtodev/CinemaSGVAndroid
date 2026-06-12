package vn.edu.tdc.cinemasgv.Adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import vn.edu.tdc.cinemasgv.Models.TaiKhoan
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ItemUserlistAccountBinding

class AdapterAdmin_Accounts(val context: Context, val dsTaiKhoan: ArrayList<TaiKhoan>): RecyclerView.Adapter<AdapterAdmin_Accounts.MyHolder>() {
    private var onClickItem: onClickListenerAccount? = null
    fun setOnClickListenerAccount(onClickItem: onClickListenerAccount) {
        this.onClickItem = onClickItem
    }
    override fun onCreateViewHolder(parent: ViewGroup, position: Int): MyHolder {
        val binding = ItemUserlistAccountBinding.inflate(LayoutInflater.from(context), parent, false)
        return MyHolder(binding)
    }

    override fun onBindViewHolder(holder: MyHolder,position: Int) {
        holder.pos = position
        val taiKhoan = dsTaiKhoan.get(position)
        holder.binding.tvTen.text = taiKhoan.hoTen
        holder.binding.tvSDT.text = taiKhoan.sdt
        holder.binding.tvRole.text = if(taiKhoan.quyen) "Admin" else "User"
        holder.binding.tvTinhTrang.text = if(taiKhoan.trangThai) "Open" else "Close"
        holder.binding.tvDiaChi.text = "${taiKhoan.quan}, TP. ${taiKhoan.khuVuc}"
    }

    override fun getItemCount(): Int {
        return dsTaiKhoan.size
    }

    inner class MyHolder(val binding: ItemUserlistAccountBinding) :
        RecyclerView.ViewHolder(binding.root){
        var pos: Int = 0
        val onClick = View.OnClickListener { view: View? ->
            when {
                view?.id == R.id.btnEdit -> {
                    onClickItem?.onCLickEditAccount(view, pos)
                }
                view?.id == R.id.btnDelete -> {
                    onClickItem?.onCLickDeleteAccount(view, pos)
                }else ->{}
            }
        }
        init {
            binding.btnEdit.setOnClickListener(onClick)
            binding.btnDelete.setOnClickListener(onClick)
        }

    }
    interface onClickListenerAccount {
        fun onCLickEditAccount(view: View, position: Int)
        fun onCLickDeleteAccount(view: View, position: Int)
    }
}