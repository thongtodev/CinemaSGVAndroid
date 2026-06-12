package vn.edu.tdc.cinemasgv.Widgets

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import androidx.core.view.children
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ActivityTrangChuBinding
import vn.edu.tdc.cinemasgv.databinding.ItemLichphimTrangchuBinding

class LichPhim: LinearLayout {
    private var onClickButtons: onClickListenerLichPhim? = null
    //Ủy quyền
    fun setOnClickButtonsLichPhim(onClickButtons: onClickListenerLichPhim)
    {
        this.onClickButtons = onClickButtons
    }
    private lateinit var binding: ItemLichphimTrangchuBinding
    //Định nghĩa đối tượng onClick các button
    private var onClick = OnClickListener { view ->
        view.isSelected = !view.isSelected
        //Duyệt tất cả các button trong
        for (btn in binding.root.children){
            if(btn.id != view.id){
                btn.isSelected = false
            }
        }
        //xử lý sự kiện cho từng button
        when
        {
            view.id == R.id.btnDangChieu -> onClickButtons?.onClickDangChieu(view, view.isSelected)
            view.id == R.id.btnSapChieu -> onClickButtons?.onClickSapChieu(view, view.isSelected)
            view.id == R.id.btnDacBiet -> onClickButtons?.onClickDacBiet(view, view.isSelected)
        }
    }

    //Định nghĩa các Contructor cho đối tượng
    constructor(context: Context) : super(context) {}
    constructor(context: Context, attributeSet: AttributeSet?) : super(context, attributeSet) {}
    init {
        setupLichPhim(context)
    }
    //Định nghĩa hàm xây dựng đối tượng
    private fun setupLichPhim(context: Context) {
        //Gắn giao diện cho đối tượng
        binding = ItemLichphimTrangchuBinding.inflate(LayoutInflater.from(context), this, true)
        //Bắt sự kiện cho các đối tượng button trong
        binding.btnDangChieu.setOnClickListener(onClick)
        binding.btnSapChieu.setOnClickListener(onClick)
        binding.btnDacBiet.setOnClickListener(onClick)
    }
    fun performClickDangChieu() {
        binding.btnDangChieu.performClick()
    }
    interface onClickListenerLichPhim{
        fun onClickDangChieu(view: View, isPress: Boolean)
        fun onClickSapChieu(view: View, isPress: Boolean)
        fun onClickDacBiet(view: View, isPress: Boolean)
    }
}