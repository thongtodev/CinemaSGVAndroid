package vn.edu.tdc.cinemasgv.Activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import vn.edu.tdc.cinemasgv.Adapters.AdapterInfoFilm
import vn.edu.tdc.cinemasgv.R
import com.google.firebase.database.*
import com.bumptech.glide.Glide
import com.google.firebase.firestore.FirebaseFirestore
import vn.edu.tdc.cinemasgv.Adapters.AdapterLuuNiem
import vn.edu.tdc.cinemasgv.Models.Phim
import vn.edu.tdc.cinemasgv.databinding.ActivityThongTinPhimBinding
import vn.edu.tdc.cinemasgv.Models.TinTuc

class ThongTinPhim : AppCompatActivity() {
    private lateinit var binding: ActivityThongTinPhimBinding


    private var db = FirebaseFirestore.getInstance()
    private lateinit var adapter: AdapterInfoFilm
    private var currentPhim: Phim? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityThongTinPhimBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvItemQuaLuuNiem.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        val maPhimCanLay = intent.getStringExtra("MA_PHIM") ?: ""

        getDetailMovieFirestore(maPhimCanLay)
        getListUuDai()
        setEvent()
    }

    private fun getDetailMovieFirestore(maPhim: String) {
        // Trỏ đúng vào Collection "movies" và Document "P01" như trong ảnh bạn gửi
        db.collection("movies").document(maPhim).addSnapshotListener { snapshot, e ->
            if (e != null) {
                println("Lỗi Firestore: ${e.message}")
                return@addSnapshotListener
            }

            if (snapshot != null && snapshot.exists()) {
                // Ép kiểu dữ liệu về Model Phim
                val phim = snapshot.toObject(Phim::class.java)
                phim?.let {
                    currentPhim = it
                    updateUI(it)
                }
            } else {
                println("Không tìm thấy phim này trong Firestore!")
            }
        }
    }
    private fun getListUuDai() {
        db.collection("TinTuc").get().addOnSuccessListener { snapshots ->
            if (snapshots != null) {
                val dsLinkAnh = ArrayList<String>()
                val dsIdTinTuc = ArrayList<String>()

                for (doc in snapshots) {
                    val link = doc.getString("hinhAnh")

                    val idTinTuc = doc.getString("maTinTuc") ?: doc.id

                    if (link != null) {
                        dsLinkAnh.add(link)
                        dsIdTinTuc.add(idTinTuc)
                    }
                }
                adapter = AdapterInfoFilm(this, dsLinkAnh)
                binding.rvItemQuaLuuNiem.adapter = adapter

                adapter.setOnClickListenerTinTuc(object : AdapterInfoFilm.onClickListenerTinTuc{
                    override fun onClickImage(view: View, position: Int) {
                        val idDuocChon = dsIdTinTuc[position]
                        val intent = Intent(this@ThongTinPhim, ChiTietTinTuc::class.java)
                        intent.putExtra("MA_TIN_TUC", idDuocChon)
                        startActivity(intent)
                    }
                })
            }
        }
    }
    private fun updateUI(phim: Phim) {
        binding.txtTitle.text = phim.tenPhim
        binding.txtDescription.text = phim.moTa
        binding.txtTheLoaiValue.text = phim.theLoai.joinToString(", ")
        binding.txtDaoDienValue.text = phim.daoDien
        binding.txtDienVienValue.text = phim.dienVien.joinToString(", ")
        binding.txtNgonNguValue.text = phim.ngonNgu

        // Sử dụng Glide để load ảnh từ Firebase (hinhAnh là URL)
        Glide.with(this).load(phim.hinhAnh).into(binding.imgPoster)
        Glide.with(this).load(phim.hinhAnh).into(binding.imgBg)
    }

    private fun setEvent () {
        binding.imgBack.setOnClickListener {
            finish()
        }

        binding.btnTatCa.setOnClickListener {
            val intent = Intent(this, CuaHangLuuNiem::class.java)
            startActivity(intent)
        }

        binding.btnDatVe.setOnClickListener {
            currentPhim?.let{ phim ->
                val intent = Intent(this, SelectClusterActivity::class.java)

                intent.putExtra("maPhim", phim.maPhim)
                intent.putExtra("tenPhim", phim.tenPhim)

                startActivity(intent)

            }
        }
    }
}