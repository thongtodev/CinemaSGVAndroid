package vn.edu.tdc.cinemasgv.Activities

import android.app.AlertDialog
import android.content.res.ColorStateList
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.signature.ObjectKey
import com.google.firebase.firestore.FirebaseFirestore
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import vn.edu.tdc.cinemasgv.API.DistrictsAPI
import vn.edu.tdc.cinemasgv.API.DistrictList
import vn.edu.tdc.cinemasgv.API.DistrictList1
import vn.edu.tdc.cinemasgv.API.DistrictsAPI1
import vn.edu.tdc.cinemasgv.Adapters.AdapterDialogChiTiet
import vn.edu.tdc.cinemasgv.Adapters.AdapterQuanLiChiTietSanPham
import vn.edu.tdc.cinemasgv.Adapters.AdapterQuanLiSanPham
import vn.edu.tdc.cinemasgv.Models.ChiTietSanPham
import vn.edu.tdc.cinemasgv.Models.SanPham
import vn.edu.tdc.cinemasgv.Models.City
import vn.edu.tdc.cinemasgv.Models.District3
import vn.edu.tdc.cinemasgv.Models.CinemaCluster
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.DialogSelectChiTietBinding
import vn.edu.tdc.cinemasgv.databinding.LayoutSgvStoreChonrapTinhThanhBinding
import vn.edu.tdc.cinemasgv.Adapters.AdapterSGVStoreChonRap_TinhThanh
import vn.edu.tdc.cinemasgv.databinding.ActivityQuanLySanPhamBinding

class QuanLySanPhamActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuanLySanPhamBinding
    private val db = FirebaseFirestore.getInstance()

    private var isProductTab = true
    private var listSanPham = ArrayList<SanPham>()
    private var listChiTiet = ArrayList<ChiTietSanPham>()

    // Mảng lưu ID các chi tiết sản phẩm được tích chọn
    private val selectedChiTietIds = ArrayList<String>()

    private lateinit var adapterQuanLiSanPham: AdapterQuanLiSanPham
    private lateinit var adapterQuanLiChiTietSanPham: AdapterQuanLiChiTietSanPham
    private var selectedImageUri: Uri? = null

    // Quản lý thông tin khu vực rạp chiếu phim
    private var selectedCityCode: Int = -1
    private var selectedDistrictCode: Int = -1
    private var selectedRapId: String = ""
    private var listQuan = ArrayList<District3>()

    // Danh sách tỉnh thành cố định theo cấu hình hệ thống
    private val listCitiesFixed = listOf(
        City(name = "Thành phố Hồ Chí Minh", province_code = "79"),
        City(name = "Hà Nội", province_code = "1"),
        City(name = "Đà Nẵng", province_code = "48")
    )

    private val pickMedia = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            if (isProductTab) {
                Glide.with(this).load(uri).into(binding.imgSanPham)
            } else {
                Glide.with(this).load(uri).into(binding.imgChiTiet)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityQuanLySanPhamBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setEvent()
    }

    private fun setEvent(){
        adapterQuanLiSanPham = AdapterQuanLiSanPham(listSanPham) { sp ->
            fillFormFromSanPham(sp)
        }
        adapterQuanLiChiTietSanPham = AdapterQuanLiChiTietSanPham(listChiTiet) { ctsp ->
            fillFormFromChiTietSanPham(ctsp)
        }
        binding.rvDanhSach.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvDanhSach.adapter = adapterQuanLiSanPham

        getDataFromFirebase()

        binding.root.findViewById<View>(R.id.toolbar_main_admin).findViewById<View>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        binding.edtChiTietSP.setOnClickListener {
            showCustomChiTietDialog()
        }

        binding.edtThanhPho.setOnClickListener {
            showCityDialog()
        }

        binding.edtQuan.setOnClickListener {
            if (selectedCityCode == -1) {
                Toast.makeText(this, "Vui lòng chọn Thành Phố trước!", Toast.LENGTH_SHORT).show()
            } else {
                showDistrictDialog()
            }
        }

        binding.imgSanPham.setOnClickListener { openGallery() }
        binding.imgChiTiet.setOnClickListener { openGallery() }

        binding.btnThem.setOnClickListener {
            if (isProductTab) insertSanPham() else insertChiTietSanPham()
        }

        binding.btnSua.setOnClickListener {
            if (isProductTab) updateSanPham() else updateChiTietSanPham()
        }

        binding.btnXoa.setOnClickListener {
            if (isProductTab) deleteSanPham() else deleteChiTietSanPham()
        }

        binding.btnLamMoi.setOnClickListener {
            clearForm()
        }
        binding.btnSanPham.setOnClickListener {
            switchTab(true)
        }
        binding.btnChiTietSanPham.setOnClickListener {
            switchTab(false)
        }
        switchTab(true)
    }

    private fun switchTab(productTab: Boolean) {
        val listBtn = listOf(binding.btnSanPham, binding.btnChiTietSanPham)
        this.isProductTab = productTab
        listBtn.forEach { button ->
            val isSelected = (button == binding.btnSanPham && isProductTab) ||
                    (button == binding.btnChiTietSanPham && !isProductTab)

            if (isSelected) {
                button.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#009688"))
                button.setTextColor(Color.WHITE)
            } else {
                button.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#D6D7D7"))
                button.setTextColor(Color.BLACK)
            }
        }
        if (productTab) {
            binding.coreSP.visibility = View.VISIBLE
            binding.rvDanhSach.adapter = adapterQuanLiSanPham
            adapterQuanLiSanPham.updateData(listSanPham)
            binding.coreChiTietSP.visibility = View.GONE
        } else {
            binding.coreSP.visibility = View.GONE
            binding.rvDanhSach.adapter = adapterQuanLiChiTietSanPham
            adapterQuanLiChiTietSanPham.updateData(listChiTiet)
            binding.coreChiTietSP.visibility = View.VISIBLE
        }
        clearForm()
    }

    private fun openGallery() {
        pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    private fun getDataFromFirebase() {
        db.collection("Products").addSnapshotListener { snapshot, e ->
            if (e != null || snapshot == null) return@addSnapshotListener
            listSanPham.clear()
            for (doc in snapshot) {
                val sp = doc.toObject(SanPham::class.java)
                listSanPham.add(sp)
            }
            if (isProductTab) {
                adapterQuanLiSanPham.updateData(listSanPham)
            }
        }

        db.collection("DetailsProduct").addSnapshotListener { snapshot, e ->
            if (e != null || snapshot == null) return@addSnapshotListener
            listChiTiet.clear()
            for (doc in snapshot) {
                val ct = doc.toObject(ChiTietSanPham::class.java)
                listChiTiet.add(ct)
            }
            if (isProductTab) {
                updateThanhPhanEditText()
            }
        }
    }

    private fun showCityDialog() {
        val dialogBinding = LayoutSgvStoreChonrapTinhThanhBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this).setView(dialogBinding.root).create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val listName = listCitiesFixed.map { it.name }
        val currentSelected = binding.edtThanhPho.text.toString()

        val adapter = AdapterSGVStoreChonRap_TinhThanh(this, listName, currentSelected) { nameSelected ->
            binding.edtThanhPho.setText(nameSelected)
            val matchedCity = listCitiesFixed.find { it.name == nameSelected }
            if (matchedCity != null) {
                selectedCityCode = matchedCity.province_code.toIntOrNull() ?: -1
                binding.edtQuan.text.clear()
                binding.edtRap.text.clear()
                selectedDistrictCode = -1
                selectedRapId = ""
                listQuan.clear()
                getDistrictsFromApi(selectedCityCode, 2, null)
            }
            dialog.dismiss()
        }

        dialogBinding.rcTinhThanh.adapter = adapter
        dialogBinding.rcTinhThanh.layoutManager = LinearLayoutManager(this)
        dialog.show()
    }

    private fun showDistrictDialog() {
        if (listQuan.isEmpty()) {
            Toast.makeText(this, "Danh sách quận huyện đang tải!", Toast.LENGTH_SHORT).show()
            return
        }
        val dialogBinding = LayoutSgvStoreChonrapTinhThanhBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this).setView(dialogBinding.root).create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val listName = listQuan.map { it.name }
        val currentSelected = binding.edtQuan.text.toString()

        val adapter = AdapterSGVStoreChonRap_TinhThanh(this, listName, currentSelected) { nameSelected ->
            binding.edtQuan.setText(nameSelected)
            val matchedDistrict = listQuan.find { it.name == nameSelected }
            if (matchedDistrict != null) {
                selectedDistrictCode = matchedDistrict.district_code
                binding.edtRap.text.clear()
                selectedRapId = ""
                if (selectedDistrictCode != -1) {
                    getCinemaClusterFromFirebase(selectedDistrictCode)
                }
            }
            dialog.dismiss()
        }

        dialogBinding.rcTinhThanh.adapter = adapter
        dialogBinding.rcTinhThanh.layoutManager = LinearLayoutManager(this)
        dialog.show()
    }

    private fun getDistrictsFromApi(code: Int, kv: Int, onLoaded: (() -> Unit)? = null) {
        val retrofit = Retrofit.Builder()
            .baseUrl(DistrictsAPI1.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        val districtsAPI = retrofit.create(DistrictsAPI1::class.java)
        val call = districtsAPI.getDistrictFromWebservice(code, kv)

        call.enqueue(object : Callback<DistrictList1> {
            override fun onResponse(call: Call<DistrictList1>, result: Response<DistrictList1>) {
                if (result.isSuccessful) {
                    val districtList = result.body()
                    districtList?.list?.let {
                        listQuan.clear()
                        listQuan.addAll(it)
                        onLoaded?.invoke()
                    }
                }
            }
            override fun onFailure(call: Call<DistrictList1>, result: Throwable) {
                Toast.makeText(this@QuanLySanPhamActivity, "Lỗi tải API vùng miền!", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun getCinemaClusterFromFirebase(districtCode: Int) {
        db.collection("CinemaClusters")
            .whereEqualTo("maQuan", districtCode)
            .get()
            .addOnSuccessListener { result ->
                if (result != null && !result.isEmpty) {
                    val document = result.documents[0]
                    val cluster = document.toObject(CinemaCluster::class.java)
                    if (cluster != null) {
                        binding.edtRap.setText(cluster.tenCumRap)
                        selectedRapId = cluster.id
                    }
                } else {
                    binding.edtRap.setText("Không có rạp tại khu vực này")
                    selectedRapId = ""
                }
            }
            .addOnFailureListener {
                binding.edtRap.setText("Lỗi tải rạp")
                selectedRapId = ""
            }
    }

    private fun showCustomChiTietDialog() {
        if (listChiTiet.isEmpty()) {
            Toast.makeText(this, "Vui lòng đợi danh sách chi tiết tải xong!", Toast.LENGTH_SHORT).show()
            return
        }

        val dialogBinding = DialogSelectChiTietBinding.inflate(layoutInflater)
        val builder = AlertDialog.Builder(this)
        builder.setView(dialogBinding.root)
        val dialog = builder.create()

        val dialogAdapter = AdapterDialogChiTiet(listChiTiet, selectedChiTietIds)
        dialogBinding.rvDialogChiTiet.layoutManager = LinearLayoutManager(this)
        dialogBinding.rvDialogChiTiet.adapter = dialogAdapter

        dialogBinding.btnDialogChon.setOnClickListener {
            selectedChiTietIds.clear()
            selectedChiTietIds.addAll(dialogAdapter.selectedMaSP)
            updateThanhPhanEditText()
            dialog.dismiss()
        }

        dialogBinding.btnDialogHuy.setOnClickListener {
            dialog.dismiss()
        }
        dialog.show()
    }

    private fun updateThanhPhanEditText() {
        val displayNames = listChiTiet
            .filter { selectedChiTietIds.contains(it.maChiTietSP) }
            .map { it.tenSP }
        binding.edtThanhPhanSP.setText(displayNames.joinToString(", "))
    }

    private fun fillFormFromSanPham(sp: SanPham) {
        if (isProductTab) {
            binding.edtMaSP.setText(sp.maSP)
            binding.edtTenSP.setText(sp.tenSP)
            binding.edtMoTaSP.setText(sp.motaSP)
            binding.edtGiaSP.setText(sp.gia.toString())

            when (sp.loaiSP) {
                "Special" -> binding.radSpecial.isChecked = true
                "Promotion" -> binding.radPromotion.isChecked = true
                "HotFood" -> binding.radHotFood.isChecked = true
                "Generic" -> binding.radGeneric.isChecked = true
                else -> binding.radSpecial.isChecked = true
            }

            // Đồng bộ Checkbox ngay khi bấm chọn sản phẩm
            selectedChiTietIds.clear()
            if (!sp.chiTietSP.isNullOrEmpty()) {
                selectedChiTietIds.addAll(sp.chiTietSP)
            }
            updateThanhPhanEditText()

            // Đổ dữ liệu rạp lên màn hình không cần check trạng thái hoạt động
            selectedRapId = sp.idRap
            if (selectedRapId.isNotEmpty()) {
                db.collection("CinemaClusters").document(selectedRapId).get()
                    .addOnSuccessListener { doc ->
                        if (doc.exists()) {
                            val cluster = doc.toObject(CinemaCluster::class.java)
                            cluster?.let { displayCinemaToForm(it) }
                        } else {
                            db.collection("CinemaClusters").whereEqualTo("id", selectedRapId).get()
                                .addOnSuccessListener { query ->
                                    if (query != null && !query.isEmpty) {
                                        val cluster = query.documents[0].toObject(CinemaCluster::class.java)
                                        cluster?.let { displayCinemaToForm(it) }
                                    } else {
                                        clearCinemaFieldsButKeepText(sp.idRap)
                                    }
                                }.addOnFailureListener { clearCinemaFieldsButKeepText(sp.idRap) }
                        }
                    }
                    .addOnFailureListener { clearCinemaFieldsButKeepText(sp.idRap) }
            } else {
                clearCinemaFields()
            }

            if (sp.anhSP.isNotEmpty()) {
                Glide.with(this)
                    .load(sp.anhSP)
                    .placeholder(R.drawable.man)
                    .error(R.drawable.man)
                    .signature(ObjectKey(System.currentTimeMillis().toString()))
                    .into(binding.imgSanPham)
            } else {
                binding.imgSanPham.setImageResource(R.drawable.man)
            }
        }
    }

    private fun displayCinemaToForm(cluster: CinemaCluster) {
        binding.edtThanhPho.setText(cluster.tenKhuVuc)
        binding.edtRap.setText(cluster.tenCumRap)

        selectedCityCode = cluster.maKhuVuc
        selectedDistrictCode = cluster.maQuan
        selectedRapId = cluster.id

        // Gọi API nạp huyện rồi set text để tránh đè luồng trống
        getDistrictsFromApi(selectedCityCode, 2) {
            binding.edtQuan.setText(cluster.tenQuan)
        }
    }

    private fun clearCinemaFieldsButKeepText(backupRapId: String) {
        selectedRapId = backupRapId
        binding.edtRap.setText(backupRapId)
    }

    private fun clearCinemaFields() {
        binding.edtThanhPho.text.clear()
        binding.edtQuan.text.clear()
        binding.edtRap.text.clear()
        selectedCityCode = -1
        selectedDistrictCode = -1
        selectedRapId = ""
        listQuan.clear()
    }

    private fun fillFormFromChiTietSanPham(ctsp: ChiTietSanPham) {
        if (!isProductTab) {
            binding.edtMaChiTietSP.setText(ctsp.maChiTietSP)
            binding.edtTenChiTietSP.setText(ctsp.tenSP)
            binding.edtChuYSP.setText(ctsp.chuy)
            binding.edtChatLieuSP.setText(ctsp.chatlieu)
            binding.edtDungTichKichThuoc.setText(ctsp.dungtichkichthuoc)
            if (ctsp.anhSP.isNotEmpty()) {
                Glide.with(this)
                    .load(ctsp.anhSP)
                    .placeholder(R.drawable.man)
                    .error(R.drawable.man)
                    .signature(ObjectKey(System.currentTimeMillis().toString()))
                    .into(binding.imgChiTiet)
            } else {
                binding.imgSanPham.setImageResource(R.drawable.man)
            }
        }
    }

    private fun getSelectedLoaiSP(): String {
        return when {
            binding.radSpecial.isChecked -> "Special"
            binding.radPromotion.isChecked -> "Promotion"
            binding.radHotFood.isChecked -> "HotFood"
            binding.radGeneric.isChecked -> "Generic"
            else -> "Special"
        }
    }

    private fun insertSanPham() {
        val maSP = binding.edtMaSP.text.toString().trim()
        val tenSP = binding.edtTenSP.text.toString().trim()
        val moTa = binding.edtMoTaSP.text.toString().trim()
        val giaStr = binding.edtGiaSP.text.toString().trim()
        val loaiSP = getSelectedLoaiSP()

        if (maSP.isEmpty() || tenSP.isEmpty() || giaStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin sản phẩm!", Toast.LENGTH_SHORT).show()
            return
        }

        for(item in listSanPham){
            if(item.maSP == maSP) {
                Toast.makeText(this, "Mã sản phẩm này đã tồn tại!", Toast.LENGTH_SHORT).show()
                binding.edtMaSP.requestFocus()
                return
            }
        }
        val thanhPhanText = binding.edtThanhPhanSP.text.toString()
        val listThanhPhan = if (thanhPhanText.isNotEmpty()) thanhPhanText.split(", ").toList() else listOf()

        val sanPham = SanPham(
            maSP = maSP,
            tenSP = tenSP,
            motaSP = moTa,
            gia = giaStr.toLongOrNull() ?: 0,
            loaiSP = loaiSP,
            thanhPhanSP = listThanhPhan,
            chiTietSP = ArrayList(selectedChiTietIds),
            idRap = selectedRapId,
            anhSP = ""
        )
        upLoadAnhSP("insert", sanPham)
    }

    private fun updateSanPham() {
        var sanPham: SanPham? = null
        val maSP = binding.edtMaSP.text.toString().trim()
        if (maSP.isEmpty()) {
            Toast.makeText(this, "Vui lòng chọn sản phẩm cần sửa từ danh sách!", Toast.LENGTH_SHORT).show()
            return
        }
        for(item in listSanPham){
            if(item.maSP == maSP)
                sanPham = item
        }
        if(sanPham == null){
            Toast.makeText(this, "Sản phẩm không tồn tựa!", Toast.LENGTH_SHORT).show()
            binding.edtMaSP.requestFocus()
            return
        }

        val tenSP = binding.edtTenSP.text.toString().trim()
        val moTa = binding.edtMoTaSP.text.toString().trim()
        val giaStr = binding.edtGiaSP.text.toString().trim()
        val loaiSP = getSelectedLoaiSP()

        val thanhPhanText = binding.edtThanhPhanSP.text.toString()
        val listThanhPhan = if (thanhPhanText.isNotEmpty()) thanhPhanText.split(", ").toList() else listOf()

        sanPham.tenSP = tenSP
        sanPham.motaSP = moTa
        sanPham.gia = giaStr.toLongOrNull() ?: 0
        sanPham.loaiSP = loaiSP
        sanPham.thanhPhanSP = listThanhPhan
        sanPham.chiTietSP = ArrayList(selectedChiTietIds)
        sanPham.idRap = selectedRapId

        upLoadAnhSP("update", sanPham)
    }

    private fun deleteSanPham() {
        val maSP = binding.edtMaSP.text.toString().trim()
        if (maSP.isEmpty()) {
            Toast.makeText(this, "Nhập mã cần xóa!", Toast.LENGTH_SHORT).show()
            return
        }
        var sanPham: SanPham? = null
        for (item in listSanPham) {
            if (item.maSP == maSP) sanPham = item
        }
        if (sanPham == null) {
            Toast.makeText(this, "Mã sản phẩm không tồn tại!", Toast.LENGTH_SHORT).show()
            binding.edtMaSP.requestFocus()
            return
        }
        crudSanPham("delete", sanPham)
    }

    private fun insertChiTietSanPham() {
        val maChiTiet = binding.edtMaChiTietSP.text.toString().trim()
        val tenChiTiet = binding.edtTenChiTietSP.text.toString().trim()
        val dungTich = binding.edtDungTichKichThuoc.text.toString().trim()
        val chatLieu = binding.edtChatLieuSP.text.toString().trim()
        val chuY = binding.edtChuYSP.text.toString().trim()
        if (maChiTiet.isEmpty() || tenChiTiet.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập Mã và Tên chi tiết!", Toast.LENGTH_SHORT).show()
            return
        }
        for(item in listChiTiet){
            if(item.maChiTietSP == maChiTiet) {
                Toast.makeText(this, "Mã chi tiết sản phẩm đã tồn tại!", Toast.LENGTH_SHORT).show()
                binding.edtMaChiTietSP.requestFocus()
                return
            }
        }
        val chiTiet = ChiTietSanPham(
            maChiTietSP = maChiTiet,
            tenSP = tenChiTiet,
            dungtichkichthuoc = dungTich,
            chatlieu = chatLieu,
            chuy = chuY,
            anhSP = ""
        )
        upLoadAnhChiTietSP("insert",chiTiet)
    }

    private fun updateChiTietSanPham() {
        var chiTietSP: ChiTietSanPham? = null
        val maChiTiet = binding.edtMaChiTietSP.text.toString().trim()
        if (maChiTiet.isEmpty()) return
        for(item in listChiTiet){
            if(item.maChiTietSP == maChiTiet)
                chiTietSP = item
        }
        if(chiTietSP == null){
            Toast.makeText(this, "Mã chi tiết không tồn tại!", Toast.LENGTH_SHORT).show()
            binding.edtMaChiTietSP.requestFocus()
            return
        }
        val tenChiTiet = binding.edtTenChiTietSP.text.toString().trim()
        val dungTich = binding.edtDungTichKichThuoc.text.toString().trim()
        val chatLieu = binding.edtChatLieuSP.text.toString().trim()
        val chuY = binding.edtChuYSP.text.toString().trim()
        chiTietSP.tenSP = tenChiTiet
        chiTietSP.dungtichkichthuoc = dungTich
        chiTietSP.chatlieu = chatLieu
        chiTietSP.chuy = chuY
        upLoadAnhChiTietSP("update", chiTietSP)
    }

    private fun deleteChiTietSanPham() {
        val maChiTiet = binding.edtMaChiTietSP.text.toString().trim()
        if (maChiTiet.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập Mã chi tiết cần xóa!", Toast.LENGTH_SHORT).show()
            return
        }
        var chiTietSP: ChiTietSanPham? = null
        for (item in listChiTiet) {
            if (item.maChiTietSP == maChiTiet) chiTietSP = item
        }
        if (chiTietSP == null) {
            Toast.makeText(this, "Mã chi tiết không tồn tại trên hệ thống!", Toast.LENGTH_SHORT).show()
            binding.edtMaChiTietSP.requestFocus()
            return
        }
        crudChiTietSanPham("delete", chiTietSP)
    }

    private fun clearForm() {
        if (isProductTab) {
            binding.edtMaSP.text.clear()
            binding.edtTenSP.text.clear()
            binding.edtMoTaSP.text.clear()
            binding.edtGiaSP.text.clear()
            binding.edtThanhPhanSP.text.clear()
            binding.edtThanhPho.text.clear()
            binding.edtQuan.text.clear()
            binding.edtRap.text.clear()
            binding.radSpecial.isChecked = true
            binding.imgSanPham.setImageResource(R.drawable.man)
            selectedChiTietIds.clear()
            selectedCityCode = -1
            selectedDistrictCode = -1
            selectedRapId = ""
            listQuan.clear()
        } else {
            binding.edtMaChiTietSP.text.clear()
            binding.edtTenChiTietSP.text.clear()
            binding.edtDungTichKichThuoc.text.clear()
            binding.edtChatLieuSP.text.clear()
            binding.edtChuYSP.text.clear()
            binding.imgChiTiet.setImageResource(R.drawable.man)
        }
        selectedImageUri = null
    }

    private fun getFileExtension(uri: Uri): String {
        return android.webkit.MimeTypeMap.getSingleton()
            .getExtensionFromMimeType(contentResolver.getType(uri)) ?: "jpg"
    }

    private fun upLoadAnhSP(kieu: String ,sanPham: SanPham){
        if (selectedImageUri != null) {
            val extension = getFileExtension(selectedImageUri!!)
            val storageRef = com.google.firebase.storage.FirebaseStorage.getInstance().reference
            val fileRef = storageRef.child("Products/${sanPham.maSP}.$extension")

            fileRef.putFile(selectedImageUri!!)
                .addOnSuccessListener {
                    fileRef.downloadUrl.addOnSuccessListener { uri ->
                        sanPham.anhSP = uri.toString()
                        crudSanPham(kieu, sanPham)
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Lỗi tải ảnh lên Storage!", Toast.LENGTH_SHORT).show()
                }
        } else {
            crudSanPham(kieu, sanPham)
        }
    }

    private fun upLoadAnhChiTietSP(kieu: String, chiTietSP: ChiTietSanPham){
        if (selectedImageUri != null) {
            val extension = getFileExtension(selectedImageUri!!)
            val storageRef = com.google.firebase.storage.FirebaseStorage.getInstance().reference
            val fileRef = storageRef.child("Products/${chiTietSP.maChiTietSP}.$extension")

            fileRef.putFile(selectedImageUri!!)
                .addOnSuccessListener {
                    fileRef.downloadUrl.addOnSuccessListener { uri ->
                        chiTietSP.anhSP = uri.toString()
                        crudChiTietSanPham(kieu, chiTietSP)
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Lỗi tải hình ảnh chi tiết!", Toast.LENGTH_SHORT).show()
                }
        } else {
            crudChiTietSanPham(kieu, chiTietSP)
        }
    }

    private fun crudSanPham(loai: String, sanPham: SanPham){
        when (loai) {
            "insert" -> {
                db.collection("Products").document(sanPham.maSP).set(sanPham)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Thêm sản phẩm thành công!", Toast.LENGTH_SHORT).show()
                        clearForm()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Lỗi Firestore: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
            "update" -> {
                val updates = hashMapOf<String, Any>(
                    "tenSP" to sanPham.tenSP,
                    "motaSP" to sanPham.motaSP,
                    "gia" to (sanPham.gia),
                    "loaiSP" to sanPham.loaiSP,
                    "thanhPhanSP" to sanPham.thanhPhanSP,
                    "chiTietSP" to sanPham.chiTietSP,
                    "anhSP" to sanPham.anhSP,
                    "idRap" to sanPham.idRap
                )
                db.collection("Products").document(sanPham.maSP).update(updates)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Cập nhật sản phẩm thành công!", Toast.LENGTH_SHORT).show()
                        clearForm()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Lỗi cập nhật: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
            "delete" -> {
                db.collection("Products").document(sanPham.maSP).delete()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Xóa sản phẩm thành công!", Toast.LENGTH_SHORT).show()
                        clearForm()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Lỗi xóa sản phẩm: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }

    private fun crudChiTietSanPham(loai: String, chiTietSP: ChiTietSanPham){
        when (loai) {
            "insert" -> {
                db.collection("DetailsProduct").document(chiTietSP.maChiTietSP).set(chiTietSP)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Thêm chi tiết thành công!", Toast.LENGTH_SHORT).show()
                        clearForm()
                    }
            }
            "update" -> {
                var chuy = ""
                chiTietSP.chuy?.let { chuy = it }
                val updates = hashMapOf<String, Any>(
                    "tenSP" to chiTietSP.tenSP,
                    "dungtichkichthuoc" to chiTietSP.dungtichkichthuoc,
                    "chatlieu" to chiTietSP.chatlieu,
                    "chuy" to chuy,
                    "anhSP" to chiTietSP.anhSP
                )
                db.collection("DetailsProduct").document(chiTietSP.maChiTietSP).update(updates)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Cập nhật chi tiết sản phẩm thành công!", Toast.LENGTH_SHORT).show()
                        clearForm()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Lỗi cập nhật: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
            "delete" -> {
                db.collection("DetailsProduct").document(chiTietSP.maChiTietSP).delete()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Xóa chi tiết sản phẩm thành công!", Toast.LENGTH_SHORT).show()
                        clearForm()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Lỗi xóa dữ liệu: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }
}