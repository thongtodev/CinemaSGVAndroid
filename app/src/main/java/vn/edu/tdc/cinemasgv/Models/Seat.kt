package vn.edu.tdc.cinemasgv.Models

data class Seat(
    val id: String = "",
    val type: Int = 1, // 0: Trống, 1: Thường, 2: VIP, 3: Ghế Đôi
    var isSelected: Boolean = false,
    var isBooked: Boolean = false,
    var isHeld: Boolean = false,
    var heldByMe: Boolean = false
) {
    companion object {
        const val TYPE_EMPTY = 0
        const val TYPE_NORMAL = 1
        const val TYPE_VIP = 2
        const val TYPE_COUPLE = 3
    }
}