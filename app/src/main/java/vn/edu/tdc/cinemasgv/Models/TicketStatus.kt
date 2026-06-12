package vn.edu.tdc.cinemasgv.Models

import java.util.Locale

object TicketStatus {
    const val ALL = "Tất cả"

    const val CHUA_SU_DUNG = "Chưa sử dụng"
    const val DA_SU_DUNG = "Đã sử dụng"
    const val DA_HUY = "Đã hủy"
    const val HET_HAN = "Hết hạn"

    val ADMIN_STATUS_LIST = listOf(
        CHUA_SU_DUNG,
        DA_SU_DUNG,
        DA_HUY,
        HET_HAN
    )

    fun normalize(value: String?): String {
        return when (value?.trim()?.lowercase(Locale.getDefault())) {
            "chưa sử dụng", "chua su dung" -> CHUA_SU_DUNG

            // Dành cho dữ liệu cũ
            "chờ xử lý", "cho xu ly" -> CHUA_SU_DUNG
            "chờ thanh toán", "cho thanh toan" -> CHUA_SU_DUNG

            "đã sử dụng", "da su dung" -> DA_SU_DUNG

            "đã hủy", "da huy", "đã huỷ", "da huỷ" -> DA_HUY

            "hết hạn", "het han" -> HET_HAN

            else -> CHUA_SU_DUNG
        }
    }
}