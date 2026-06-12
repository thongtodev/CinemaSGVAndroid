package vn.edu.tdc.cinemasgv.Widgets

import android.content.Context
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.LayoutSanPhamWidgetBinding

class SanPhamWidget: LinearLayout {
    private lateinit var binding: LayoutSanPhamWidgetBinding
    private var onClickMyButton: OnClickMyButton? = null

    constructor(context: Context?) : super(context){
        init(context)
    }

    constructor(context: Context?, attrs: AttributeSet?) : super(context, attrs){
        init(context)
    }

    private fun init(context: Context?) {
        if (context != null) {
            setupPlayer(context)
        }
    }

    private fun setupPlayer(context: Context){
        // Định dạng inflate ViewBinding cho Widget
        binding = LayoutSanPhamWidgetBinding.inflate(LayoutInflater.from(context), this)

        // Danh sách 4 nút tương ứng với 4 loại sản phẩm mới
        val buttons = listOf(
            binding.btnSgvStoreSpecial,
            binding.btnSgvStorePromotion,
            binding.btnSgvStoreHotfood,
            binding.btnSgvStoreGeneric
        )

        buttons.forEach { view ->
            view.setOnClickListener {
                updateUI(view.id)
                onClickMyButton?.onClick(view, true)
            }
        }

        // MẶC ĐỊNH BAN ĐẦU: Gọi hàm hiển thị toàn bộ (All) trước khi người dùng bấm lọc
        performDisplayAllByDefault()
    }

    // Hàm xử lý hiển thị trạng thái mặc định: Hiển thị TOÀN BỘ sản phẩm
    private fun performDisplayAllByDefault() {
        val colorActive = Color.parseColor("#F56754")

        // Làm sáng tất cả các Tab và Icon (hoặc bạn có thể sửa thành ẩn thanh gạch chân bên dưới)
        binding.tvSpecial.setTextColor(colorActive)
        binding.tvPromotion.setTextColor(colorActive)
        binding.tvHotFood.setTextColor(colorActive)
        binding.tvGeneric.setTextColor(colorActive)

        setGrayscale(binding.imgSpecial, false)
        setGrayscale(binding.imgPromotion, false)
        setGrayscale(binding.imgHotFood, false)
        setGrayscale(binding.imgGeneric, false)

        // Hiển thị thanh gạch dưới cho tất cả hoặc ẩn hết tùy cấu hình (đang để hiển thị đều)
        binding.viewBtnSgvStoreSpecial.setBackgroundColor(colorActive)
        binding.viewBtnSgvStorePromotion.setBackgroundColor(colorActive)
        binding.viewBtnSgvStoreHotfood.setBackgroundColor(colorActive)
        binding.viewBtnSgvStoreGeneric.setBackgroundColor(colorActive)
    }

    // Cập nhật giao diện khi bắt đầu vào chế độ LỌC từng loại sản phẩm
    private fun updateUI(selectedId: Int) {
        val colorActive = Color.parseColor("#F56754")
        val colorInactive = Color.parseColor("#8E8E8E")

        // 1. Tab Special
        val isSpecialSelected = (selectedId == R.id.btn_sgv_store_special)
        binding.viewBtnSgvStoreSpecial.setBackgroundColor(if (isSpecialSelected) colorActive else Color.TRANSPARENT)
        binding.tvSpecial.setTextColor(if (isSpecialSelected) colorActive else colorInactive)
        setGrayscale(binding.imgSpecial, !isSpecialSelected)

        // 2. Tab Promotion
        val isPromotionSelected = (selectedId == R.id.btn_sgv_store_promotion)
        binding.viewBtnSgvStorePromotion.setBackgroundColor(if (isPromotionSelected) colorActive else Color.TRANSPARENT)
        binding.tvPromotion.setTextColor(if (isPromotionSelected) colorActive else colorInactive)
        setGrayscale(binding.imgPromotion, !isPromotionSelected)

        // 3. Tab Hot Food
        val isHotFoodSelected = (selectedId == R.id.btn_sgv_store_hotfood)
        binding.viewBtnSgvStoreHotfood.setBackgroundColor(if (isHotFoodSelected) colorActive else Color.TRANSPARENT)
        binding.tvHotFood.setTextColor(if (isHotFoodSelected) colorActive else colorInactive)
        setGrayscale(binding.imgHotFood, !isHotFoodSelected)

        // 4. Tab Generic
        val isGenericSelected = (selectedId == R.id.btn_sgv_store_generic)
        binding.viewBtnSgvStoreGeneric.setBackgroundColor(if (isGenericSelected) colorActive else Color.TRANSPARENT)
        binding.tvGeneric.setTextColor(if (isGenericSelected) colorActive else colorInactive)
        setGrayscale(binding.imgGeneric, !isGenericSelected)
    }

    fun setGrayscale(imageView: ImageView, isGray: Boolean) {
        if (isGray) {
            val matrix = ColorMatrix()
            matrix.setSaturation(0f)
            val filter = ColorMatrixColorFilter(matrix)
            imageView.colorFilter = filter
            imageView.alpha = 0.5f
        } else {
            imageView.colorFilter = null
            imageView.alpha = 1.0f
        }
    }

    // Hàm gọi từ bên ngoài để reset trạng thái về hiển thị tất cả (All)
    fun performOnClickSanPhamALl(){
        performDisplayAllByDefault()
    }

    fun setOnClickMyButton(onClickMyButton: OnClickMyButton) {
        this.onClickMyButton = onClickMyButton
    }

    interface OnClickMyButton{
        fun onClick(view: View, isPressed: Boolean)
    }
}