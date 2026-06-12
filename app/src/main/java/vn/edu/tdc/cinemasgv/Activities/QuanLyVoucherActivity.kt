package vn.edu.tdc.cinemasgv.Activities

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.res.ColorStateList
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.signature.ObjectKey
import com.google.firebase.firestore.FirebaseFirestore
import vn.edu.tdc.cinemasgv.Adapters.AdapterQuanLiPhanLoaiVoucher
import vn.edu.tdc.cinemasgv.Adapters.AdapterQuanLiVoucher
import vn.edu.tdc.cinemasgv.Models.PhanLoaiVoucher
import vn.edu.tdc.cinemasgv.Models.TaiKhoan
import vn.edu.tdc.cinemasgv.Models.Voucher
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.ActivityQuanLyVoucherBinding
import java.util.Calendar

class QuanLyVoucherActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuanLyVoucherBinding
    private val db = FirebaseFirestore.getInstance()

    private var isVoucherTab = true
    private val tenPhanLoaiList = listOf<String>()
    private var listVoucher = ArrayList<Voucher>()
    private var listPhanLoai = ArrayList<PhanLoaiVoucher>()
    private var listTaiKhoan = ArrayList<TaiKhoan>()
    private var selectedTaiKhoanIds = ArrayList<String>()
    private var selectedImageUri: Uri? = null
    private var idTK = listOf<String>()
    private var idVoucherDelete = ""

    private lateinit var adapterVoucher: AdapterQuanLiVoucher
    private lateinit var adapterPhanLoaiVoucher: AdapterQuanLiPhanLoaiVoucher

    private val pickMedia =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                selectedImageUri = uri
                if (isVoucherTab) {
                    Glide.with(this).load(uri).into(binding.imgAnhVoucher)
                } else {
                    Glide.with(this).load(uri).into(binding.imgAnhPLVoucher)
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityQuanLyVoucherBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setEvent()
    }

    private fun setEvent() {
        binding.rvDanhSach.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        getDataFromFirebase()

        adapterVoucher = AdapterQuanLiVoucher(listVoucher) { vc -> fillFormFromVoucher(vc) }
        adapterPhanLoaiVoucher =
            AdapterQuanLiPhanLoaiVoucher(listPhanLoai) { pl -> fillFormFromPhanLoai(pl) }
        binding.rvDanhSach.adapter = adapterVoucher

        binding.toolbarMainAdmin.findViewById<View>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        binding.edtTaiKhoanNhan.setOnClickListener {
            showCustomTaiKhoanDialog()
        }

        binding.edtHanBatDau.setOnClickListener {
            showDatePicker { date ->
                binding.edtHanBatDau.setText(
                    date
                )
            }
        }
        binding.edtHanKetThuc.setOnClickListener {
            showDatePicker { date ->
                binding.edtHanKetThuc.setText(
                    date
                )
            }
        }

        binding.imgAnhVoucher.setOnClickListener { openGallery() }
        binding.imgAnhPLVoucher.setOnClickListener { openGallery() }

        binding.btnThem.setOnClickListener {
            if (isVoucherTab) insertVoucher() else insertPhanLoaiVoucher()
        }

        binding.btnSua.setOnClickListener {
            if (isVoucherTab) updateVoucher() else updatePhanLoaiVoucher()
        }

        binding.btnXoa.setOnClickListener {
            if (isVoucherTab) deleteVoucher() else deletePhanLoaiVoucher()
        }

        binding.btnLamMoi.setOnClickListener {
            clearForm()
        }

        binding.btnTabVoucher.setOnClickListener {
            switchTab(true)
        }

        binding.btnTabChiTietVoucher.setOnClickListener {
            switchTab(false)
        }
        switchTab(true)
    }

    private fun switchTab(voucherTab: Boolean) {
        this.isVoucherTab = voucherTab
        val listBtn = listOf(binding.btnTabVoucher, binding.btnTabChiTietVoucher)

        listBtn.forEach { button ->
            val isSelected = (button == binding.btnTabVoucher && isVoucherTab) ||
                    (button == binding.btnTabChiTietVoucher && !isVoucherTab)

            if (isSelected) {
                button.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#009688"))
                button.setTextColor(Color.WHITE)
            } else {
                button.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#D6D7D7"))
                button.setTextColor(Color.BLACK)
            }
        }

        if (voucherTab) {
            binding.coreVoucher.visibility = View.VISIBLE
            binding.corePhanLoaiVoucher.visibility = View.GONE
            binding.rvDanhSach.adapter = adapterVoucher
        } else {
            binding.coreVoucher.visibility = View.GONE
            binding.corePhanLoaiVoucher.visibility = View.VISIBLE
            binding.rvDanhSach.adapter = adapterPhanLoaiVoucher
        }
        clearForm()
    }

    private fun openGallery() {
        pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    private fun showDatePicker(onDateSelected: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog =
            DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
                val formattedDate =
                    String.format("%02d/%02d/%04d", selectedDay, selectedMonth + 1, selectedYear)
                onDateSelected(formattedDate)
            }, year, month, day)
        datePickerDialog.show()
    }

    private fun getDataFromFirebase() {
        db.collection("Vouchers").addSnapshotListener { snapshot, e ->
            if (e != null || snapshot == null) return@addSnapshotListener
            listVoucher.clear()
            for (doc in snapshot) {
                val vc = doc.toObject(Voucher::class.java)
                listVoucher.add(vc)
            }
            adapterVoucher.notifyDataSetChanged()
        }

        db.collection("ClassificationVouchers").addSnapshotListener { snapshot, e ->
            if (e != null || snapshot == null) return@addSnapshotListener
            listPhanLoai.clear()

            for (doc in snapshot) {
                val pl = doc.toObject(PhanLoaiVoucher::class.java)
                listPhanLoai.add(pl)
            }

            // LẤY MẢNG TÊN BẰNG MAP:
            val tenPhanLoaiList = listPhanLoai.map { it.tenPhanLoai }

            // Đưa vào SpinnerAdapter cực kỳ gọn gàng
            val spinnerAdapter =
                ArrayAdapter(this, android.R.layout.simple_spinner_item, tenPhanLoaiList)
            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spnPhanLoai.adapter = spinnerAdapter

            adapterPhanLoaiVoucher.notifyDataSetChanged()
        }

        db.collection("Accounts").addSnapshotListener { snapshot, e ->
            if (e != null || snapshot == null) return@addSnapshotListener
            listTaiKhoan.clear()
            for (doc in snapshot) {
                val tk = doc.toObject(TaiKhoan::class.java)
                listTaiKhoan.add(tk)
            }
        }
    }

    private fun showCustomTaiKhoanDialog() {
        if (listTaiKhoan.isEmpty()) {
            Toast.makeText(this, "Không tìm thấy tài khoản nào trên hệ thống!", Toast.LENGTH_SHORT)
                .show()
            return
        }

        val displayItems = listTaiKhoan.map { "${it.hoTen} (${it.sdt})" }.toTypedArray()
        val checkedItems =
            BooleanArray(listTaiKhoan.size) { i -> selectedTaiKhoanIds.contains(listTaiKhoan[i].sdt) }
        val tempSelected = ArrayList(selectedTaiKhoanIds)

        AlertDialog.Builder(this)
            .setTitle("Chọn tài khoản nhận Voucher")
            .setMultiChoiceItems(displayItems, checkedItems) { _, which, isChecked ->
                val accountId = listTaiKhoan[which].sdt
                if (isChecked) {
                    if (!tempSelected.contains(accountId)) tempSelected.add(accountId)
                } else {
                    tempSelected.remove(accountId)
                }
            }
            .setPositiveButton("Chọn") { dialog, _ ->
                selectedTaiKhoanIds = ArrayList(tempSelected)
                binding.edtTaiKhoanNhan.setText(selectedTaiKhoanIds.joinToString(", "))
                dialog.dismiss()
            }
            .setNegativeButton("Hủy") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun fillFormFromVoucher(vc: Voucher) {
        if (isVoucherTab) {
            binding.edtIdVoucher.setText(vc.idVoucher)
            binding.edtThuongHieu.setText(vc.thuonghieu)
            binding.edtTenVoucher.setText(vc.tenVoucher)
            binding.edtDiemChi.setText(vc.diemChi.toString())
            binding.edtHanBatDau.setText(vc.hanBatDau)
            binding.edtHanKetThuc.setText(vc.hanKetThuc)
            binding.edtGiaTriThucTe.setText(vc.giaTriThucTe)
            binding.edtMoTa.setText(vc.moTa)

            binding.edtTTBoSungVoucher.setText(vc.thongTinBoSung?.joinToString(". ") ?: "")
            binding.edtHuongDanDoiVoucher.setText(vc.huongDanDoi.joinToString(". "))
            binding.edtDieuKienVoucher.setText(vc.dieuKienApDung.joinToString(". "))
            binding.edtHeThongApDungVoucher.setText(vc.heThongApDung.joinToString(". "))
            binding.edtLoiKetVoucher.setText(vc.loiKet)

            selectedTaiKhoanIds = ArrayList(vc.idTk)
            binding.edtTaiKhoanNhan.setText(selectedTaiKhoanIds.joinToString(", "))

            val index = listPhanLoai.indexOfFirst { it.idPhanLoai == vc.idphanLoai }
            if (index != -1) binding.spnPhanLoai.setSelection(index)

            if (vc.anhVoucher.isNotEmpty()) {
                Glide.with(this).load(vc.anhVoucher)
                    .signature(ObjectKey(System.currentTimeMillis().toString()))
                    .into(binding.imgAnhVoucher)
            } else {
                binding.imgAnhVoucher.setImageResource(R.drawable.img_default)
            }
        }
    }

    private fun fillFormFromPhanLoai(pl: PhanLoaiVoucher) {
        if (!isVoucherTab) {
            binding.edtIdPLVoucher.setText(pl.idPhanLoai)
            binding.edtTenPLVoucher.setText(pl.tenPhanLoai)

            if (pl.anhPhanLoai.isNotEmpty()) {
                Glide.with(this).load(pl.anhPhanLoai)
                    .signature(ObjectKey(System.currentTimeMillis().toString()))
                    .into(binding.imgAnhPLVoucher)
            } else {
                binding.imgAnhPLVoucher.setImageResource(R.drawable.img_default)
            }
        }
    }

    private fun splitTextToList(text: String): List<String> {
        if (text.isEmpty()) return listOf()
        return text.split(". ").map { it.trim() }.filter { it.isNotEmpty() }
    }

    private fun insertVoucher() {
        val idVoucher = binding.edtIdVoucher.text.toString().trim()
        val thuongHieu = binding.edtThuongHieu.text.toString().trim()
        val tenVoucher = binding.edtTenVoucher.text.toString().trim()
        val diemChiStr = binding.edtDiemChi.text.toString().trim()

        if (idVoucher.isEmpty() || tenVoucher.isEmpty() || diemChiStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đầy đủ Mã, Tên và Điểm chi!", Toast.LENGTH_SHORT)
                .show()
            return
        }
        for (item in listVoucher) {
            if (item.idVoucher == idVoucher) {
                Toast.makeText(this, "Mã Voucher đã tồn tại!", Toast.LENGTH_SHORT).show()
                return
            }
        }

        val selectedIndex = binding.spnPhanLoai.selectedItemPosition
        val idPhanLoai = if (selectedIndex != -1) listPhanLoai[selectedIndex].idPhanLoai else ""

        val voucher = Voucher(
            idVoucher = idVoucher,
            thuonghieu = thuongHieu,
            tenVoucher = tenVoucher,
            diemChi = diemChiStr.toIntOrNull() ?: 0,
            hanBatDau = binding.edtHanBatDau.text.toString(),
            hanKetThuc = binding.edtHanKetThuc.text.toString(),
            giaTriThucTe = binding.edtGiaTriThucTe.text.toString().trim(),
            moTa = binding.edtMoTa.text.toString().trim(),
            idphanLoai = idPhanLoai,
            idTk = selectedTaiKhoanIds,
            thongTinBoSung = splitTextToList(binding.edtTTBoSungVoucher.text.toString()),
            huongDanDoi = splitTextToList(binding.edtHuongDanDoiVoucher.text.toString()),
            dieuKienApDung = splitTextToList(binding.edtDieuKienVoucher.text.toString()),
            heThongApDung = splitTextToList(binding.edtHeThongApDungVoucher.text.toString()),
            loiKet = binding.edtLoiKetVoucher.text.toString().trim(),
            anhVoucher = ""
        )
        uploadAnhVoucher("insert", voucher)
    }

    private fun updateVoucher() {
        val idVoucher = binding.edtIdVoucher.text.toString().trim()
        val voucher = listVoucher.find { it.idVoucher == idVoucher }
        if (voucher == null) {
            Toast.makeText(this, "Mã Voucher không tồn tại!", Toast.LENGTH_SHORT).show()
            return
        }
        idTK = voucher.idTk
        val selectedIndex = binding.spnPhanLoai.selectedItemPosition
        val idPhanLoai = if (selectedIndex != -1) listPhanLoai[selectedIndex].idPhanLoai else ""

        voucher.thuonghieu = binding.edtThuongHieu.text.toString().trim()
        voucher.tenVoucher = binding.edtTenVoucher.text.toString().trim()
        voucher.diemChi = binding.edtDiemChi.text.toString().trim().toIntOrNull() ?: 0
        voucher.hanBatDau = binding.edtHanBatDau.text.toString()
        voucher.hanKetThuc = binding.edtHanKetThuc.text.toString()
        voucher.giaTriThucTe = binding.edtGiaTriThucTe.text.toString().trim()
        voucher.moTa = binding.edtMoTa.text.toString().trim()
        voucher.idphanLoai = idPhanLoai
        voucher.idTk = selectedTaiKhoanIds
        voucher.loiKet = binding.edtLoiKetVoucher.text.toString().trim()

        voucher.thongTinBoSung = splitTextToList(binding.edtTTBoSungVoucher.text.toString())
        voucher.huongDanDoi = splitTextToList(binding.edtHuongDanDoiVoucher.text.toString())
        voucher.dieuKienApDung = splitTextToList(binding.edtDieuKienVoucher.text.toString())
        voucher.heThongApDung = splitTextToList(binding.edtHeThongApDungVoucher.text.toString())

        uploadAnhVoucher("update", voucher)
    }

    private fun deleteVoucher() {
        val idVoucher = binding.edtIdVoucher.text.toString().trim()
        val voucher = listVoucher.find { it.idVoucher == idVoucher }
        if (voucher == null) {
            Toast.makeText(this, "Mã Voucher không tồn tại!", Toast.LENGTH_SHORT).show()
            return
        }
        idTK = voucher.idTk
        idVoucherDelete = voucher.idVoucher
        crudVoucher("delete", voucher)
    }

    private fun insertPhanLoaiVoucher() {
        val idPL = binding.edtIdPLVoucher.text.toString().trim()
        val tenPL = binding.edtTenPLVoucher.text.toString().trim()
        if (idPL.isEmpty() || tenPL.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đủ Mã và Tên phân loại!", Toast.LENGTH_SHORT).show()
            return
        }
        if (listPhanLoai.any { it.idPhanLoai == idPL }) {
            Toast.makeText(this, "Mã phân loại đã tồn tại!", Toast.LENGTH_SHORT).show()
            return
        }
        val phanLoai = PhanLoaiVoucher(idPhanLoai = idPL, tenPhanLoai = tenPL, anhPhanLoai = "")
        uploadAnhPhanLoai("insert", phanLoai)
    }

    private fun updatePhanLoaiVoucher() {
        val idPL = binding.edtIdPLVoucher.text.toString().trim()
        val phanLoai = listPhanLoai.find { it.idPhanLoai == idPL }
        if (phanLoai == null) {
            Toast.makeText(this, "Mã phân loại không tồn tại!", Toast.LENGTH_SHORT).show()
            return
        }
        phanLoai.tenPhanLoai = binding.edtTenPLVoucher.text.toString().trim()
        uploadAnhPhanLoai("update", phanLoai)
    }

    private fun deletePhanLoaiVoucher() {
        val idPL = binding.edtIdPLVoucher.text.toString().trim()
        val phanLoai = listPhanLoai.find { it.idPhanLoai == idPL }
        if (phanLoai == null) {
            Toast.makeText(this, "Mã phân loại không tồn tại!", Toast.LENGTH_SHORT).show()
            return
        }
        crudPhanLoaiVoucher("delete", phanLoai)
    }

    private fun clearForm() {
        if (isVoucherTab) {
            binding.edtIdVoucher.text.clear()
            binding.edtThuongHieu.text.clear()
            binding.edtTenVoucher.text.clear()
            binding.edtDiemChi.text.clear()
            binding.edtHanBatDau.text.clear()
            binding.edtHanKetThuc.text.clear()
            binding.edtGiaTriThucTe.text.clear()
            binding.edtMoTa.text.clear()
            binding.edtTaiKhoanNhan.text.clear()
            binding.edtTTBoSungVoucher.text.clear()
            binding.edtHuongDanDoiVoucher.text.clear()
            binding.edtDieuKienVoucher.text.clear()
            binding.edtHeThongApDungVoucher.text.clear()
            binding.edtLoiKetVoucher.text.clear()
            binding.imgAnhVoucher.setImageResource(R.drawable.img_default)
            selectedTaiKhoanIds.clear()
        } else {
            binding.edtIdPLVoucher.text.clear()
            binding.edtTenPLVoucher.text.clear()
            binding.imgAnhPLVoucher.setImageResource(R.drawable.img_default)
        }
        selectedImageUri = null
    }

    private fun getFileExtension(uri: Uri): String {
        return android.webkit.MimeTypeMap.getSingleton()
            .getExtensionFromMimeType(contentResolver.getType(uri)) ?: "jpg"
    }

    private fun uploadAnhVoucher(kieu: String, voucher: Voucher) {
        if (selectedImageUri != null) {
            val extension = getFileExtension(selectedImageUri!!)
            val storageRef = com.google.firebase.storage.FirebaseStorage.getInstance().reference
            val fileRef = storageRef.child("Vouchers/${voucher.idVoucher}.$extension")

            fileRef.putFile(selectedImageUri!!)
                .addOnSuccessListener {
                    fileRef.downloadUrl.addOnSuccessListener { uri ->
                        voucher.anhVoucher = uri.toString()
                        crudVoucher(kieu, voucher)
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(
                        this,
                        "Lỗi tải ảnh hệ thống",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        } else {
            val oldVoucher = listVoucher.find { it.idVoucher == voucher.idVoucher }
            if (oldVoucher != null) {
                voucher.anhVoucher = oldVoucher.anhVoucher
            }
            crudVoucher(kieu, voucher)
        }
    }

    private fun uploadAnhPhanLoai(kieu: String, phanLoai: PhanLoaiVoucher) {
        if (selectedImageUri != null) {
            val extension = getFileExtension(selectedImageUri!!)
            val storageRef = com.google.firebase.storage.FirebaseStorage.getInstance().reference
            val fileRef =
                storageRef.child("ClassificationVouchers/${phanLoai.idPhanLoai}.$extension")

            fileRef.putFile(selectedImageUri!!)
                .addOnSuccessListener {
                    fileRef.downloadUrl.addOnSuccessListener { uri ->
                        phanLoai.anhPhanLoai = uri.toString()
                        crudPhanLoaiVoucher(kieu, phanLoai)
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(
                        this,
                        "Lỗi tải ảnh hệ thống",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        } else {
            val oldPhanLoai = listPhanLoai.find { it.idPhanLoai == phanLoai.idPhanLoai }
            if (oldPhanLoai != null) {
                phanLoai.anhPhanLoai = oldPhanLoai.anhPhanLoai
            }
            crudPhanLoaiVoucher(kieu, phanLoai)
        }
    }

    private fun crudVoucher(loai: String, voucher: Voucher) {
        val docRef = db.collection("Vouchers").document(voucher.idVoucher)
        when (loai) {
            "insert" -> {
                docRef.set(voucher).addOnSuccessListener {
                    Toast.makeText(this, "Thêm Voucher thành công!", Toast.LENGTH_SHORT).show()
                    updateVoucherToUser(voucher, false)
                    clearForm()
                }
            }

            "update" -> {
                val updates = hashMapOf(
                    "thuonghieu" to voucher.thuonghieu,
                    "tenVoucher" to voucher.tenVoucher,
                    "diemChi" to voucher.diemChi,
                    "hanBatDau" to voucher.hanBatDau,
                    "hanKetThuc" to voucher.hanKetThuc,
                    "anhVoucher" to voucher.anhVoucher,
                    "giaTriThucTe" to voucher.giaTriThucTe,
                    "moTa" to voucher.moTa,
                    "thongTinBoSung" to (voucher.thongTinBoSung ?: listOf<String>()),
                    "huongDanDoi" to voucher.huongDanDoi,
                    "dieuKienApDung" to voucher.dieuKienApDung,
                    "heThongApDung" to voucher.heThongApDung,
                    "loiKet" to voucher.loiKet,
                    "idphanLoai" to voucher.idphanLoai,
                    "idTk" to voucher.idTk
                )
                docRef.update(updates as Map<String, Any>).addOnSuccessListener {
                    Toast.makeText(this, "Cập nhật Voucher thành công!", Toast.LENGTH_SHORT).show()
                    updateVoucherToUser(voucher, false)
                    clearForm()
                }
            }

            "delete" -> {
                docRef.delete().addOnSuccessListener {
                    Toast.makeText(this, "Xóa Voucher thành công!", Toast.LENGTH_SHORT).show()
                    updateVoucherToUser(voucher, true)

                    clearForm()
                }
            }
        }
    }

    private fun crudPhanLoaiVoucher(loai: String, phanLoai: PhanLoaiVoucher) {
        val docRef = db.collection("ClassificationVouchers").document(phanLoai.idPhanLoai)
        when (loai) {
            "insert" -> {
                docRef.set(phanLoai).addOnSuccessListener {
                    Toast.makeText(this, "Thêm phân loại thành công!", Toast.LENGTH_SHORT).show()
                    clearForm()
                }
            }

            "update" -> {
                val updates = hashMapOf<String, Any>(
                    "tenPhanLoai" to phanLoai.tenPhanLoai,
                    "anhPhanLoai" to phanLoai.anhPhanLoai
                )
                docRef.update(updates).addOnSuccessListener {
                    Toast.makeText(this, "Cập nhật phân loại thành công!", Toast.LENGTH_SHORT)
                        .show()
                    clearForm()
                }
            }

            "delete" -> {
                docRef.delete().addOnSuccessListener {
                    Toast.makeText(this, "Xóa phân loại thành công!", Toast.LENGTH_SHORT).show()
                    clearForm()
                }
            }
        }
    }

    private fun updateVoucherToUser(voucher: Voucher, xoaVoucher: Boolean) {
        if (xoaVoucher) {
            for (item in idTK) {
                val dbRef = db.collection("Accounts").document(item)
                dbRef.get()
                    .addOnSuccessListener { document ->
                        if (document.exists()) {
                            val user = document.toObject(TaiKhoan::class.java)!!
                            user.listVoucher.removeAll { it.idVoucher == idVoucherDelete }
                            // Lưu lại lên Firestore
                            dbRef.update("listVoucher", user.listVoucher)
                        }
                    }
            }
            return
        }

        val list = idTK.filter { it !in voucher.idTk }
        for (item in list) {
            val dbRef = db.collection("Accounts").document(item)
            dbRef.get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        val user = document.toObject(TaiKhoan::class.java)!!
                        user.listVoucher.removeAll { it.idVoucher == voucher.idVoucher }
                        // Lưu lại lên Firestore
                        dbRef.update("listVoucher", user.listVoucher)
                    }
                }
        }
        for (item in voucher.idTk) {
            val dbRef = db.collection("Accounts").document(item)
            dbRef.get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        val user = document.toObject(TaiKhoan::class.java)!!
                        // Tìm vị trí của Voucher có idVoucher trùng trong danh sách của User
                        val index =
                            user.listVoucher.indexOfFirst { it.idVoucher == voucher.idVoucher }
                        if (index != -1) {
                            // NẾU TRÙNG: Cập nhật đè dữ liệu mới lên vị trí đó
                            user.listVoucher[index] = voucher
                        } else {
                            // NẾU KHÔNG TRÙNG: Thêm mới vào danh sách
                            user.listVoucher.add(voucher)
                        }
                        // Lưu lại lên Firestore
                        dbRef.update("listVoucher", user.listVoucher)
                    }
                }
        }
    }
}