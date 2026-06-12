package vn.edu.tdc.cinemasgv.Widgets

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import androidx.core.view.children
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.NavHeaderBinding

class NavigationView: LinearLayout {
    private var onClickButtons: onClickListenerNavigationView? = null
    //Ủy quyền
    fun setOnClickButtonsLichPhim(onClickButtons: onClickListenerNavigationView)
    {
        this.onClickButtons = onClickButtons
    }
    private lateinit var binding: NavHeaderBinding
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
            view.id == R.id.btnThongBao -> onClickButtons?.onClickThongBao(view, view.isSelected)
            view.id == R.id.btnSetting -> onClickButtons?.onClickSetting(view, view.isSelected)
            view.id == R.id.btnDatVeTheoPhim -> onClickButtons?.onClickTheoPhim(view, view.isSelected)
            view.id == R.id.btnDatVeTheoRap -> onClickButtons?.onClickTheoRap(view, view.isSelected)
            view.id == R.id.btnTrangChu -> onClickButtons?.onClickTrangChu(view, view.isSelected)
            view.id == R.id.btnThanhVien -> onClickButtons?.onClickThanhVien(view, view.isSelected)
            view.id == R.id.btnStore -> onClickButtons?.onClickStore(view, view.isSelected)
            view.id == R.id.btnVe -> onClickButtons?.onClickVe(view, view.isSelected)
            view.id == R.id.btnUuDai -> onClickButtons?.onClickUuDai(view, view.isSelected)
            view.id == R.id.btnThongTin -> onClickButtons?.onClickThongTin(view, view.isSelected)
            view.id == R.id.btnDangXuat -> onClickButtons?.onClickDangXuat(view, view.isSelected)
        }
    }

    //Định nghĩa các Contructor cho đối tượng
    constructor(context: Context) : super(context) {}
    constructor(context: Context, attributeSet: AttributeSet?) : super(context, attributeSet) {}
    init {
        setTupLichPhim(context)
    }
    //Định nghĩa hàm xây dựng đối tượng
    private fun setTupLichPhim(context: Context) {
        //Gắn giao diện cho đối tượng
        binding = NavHeaderBinding.inflate(LayoutInflater.from(context), this, true)
        //Bắt sự kiện cho các đối tượng button trong
        binding.btnThongBao.setOnClickListener(onClick)
        binding.btnSetting.setOnClickListener(onClick)
        binding.btnTrangChu.setOnClickListener(onClick)
        binding.btnDatVeTheoPhim.setOnClickListener(onClick)
        binding.btnDatVeTheoRap.setOnClickListener(onClick)
        binding.btnThanhVien.setOnClickListener(onClick)
        binding.btnStore.setOnClickListener(onClick)
        binding.btnVe.setOnClickListener(onClick)
        binding.btnUuDai.setOnClickListener(onClick)
        binding.btnThongTin.setOnClickListener(onClick)
        binding.btnDangXuat.setOnClickListener(onClick)
    }
    interface onClickListenerNavigationView{
        fun onClickThongBao(view: View, isPress: Boolean)
        fun onClickSetting(view: View, isPress: Boolean)
        fun onClickTheoPhim(view: View, isPress: Boolean)
        fun onClickTheoRap(view: View, isPress: Boolean)
        fun onClickTrangChu(view: View, isPress: Boolean)
        fun onClickThanhVien(view: View, isPress: Boolean)
        fun onClickStore(view: View, isPress: Boolean)
        fun onClickVe(view: View, isPress: Boolean)
        fun onClickUuDai(view: View, isPress: Boolean)
        fun onClickThongTin(view: View, isPress: Boolean)
        fun onClickDangXuat(view: View, isPress: Boolean)
    }
}