package vn.edu.tdc.cinemasgv.Activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import vn.edu.tdc.cinemasgv.Adapters.LichChieuAdapter
import vn.edu.tdc.cinemasgv.Adapters.NgayChieuAdapter
import vn.edu.tdc.cinemasgv.databinding.LichChieuLayoutBinding
import vn.edu.tdc.cinemasgv.Models.CumRap
import vn.edu.tdc.cinemasgv.Models.LichChieu
import vn.edu.tdc.cinemasgv.Models.NgayChieu
import com.google.firebase.firestore.FirebaseFirestore

class LichChieuActivity : AppCompatActivity() {


    private lateinit var binding: LichChieuLayoutBinding

    private lateinit var lichChieuAdapter: LichChieuAdapter

    private lateinit var ngayAdapter: NgayChieuAdapter

    private val db = FirebaseFirestore.getInstance()

    private val dsCumRap = mutableListOf<CumRap>()

    private val dsNgay = mutableListOf<NgayChieu>()

    private var ngayDangChon = ""

    private var maPhim = ""
    private var tenPhim = ""

    private var maCumRap = ""
    private var tenCumRap = ""
    private var diaChiCumRap = ""

    private var tenKhuVuc = ""
    private var tenQuan = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding =
            LichChieuLayoutBinding.inflate(
                layoutInflater
            )

        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
            finish()
        }

        maPhim = intent.getStringExtra("maPhim") ?: ""
        tenPhim = intent.getStringExtra("tenPhim") ?: ""

        maCumRap = intent.getStringExtra("maCumRap") ?: ""
        tenCumRap = intent.getStringExtra("tenCumRap") ?: ""
        diaChiCumRap = intent.getStringExtra("diaChiCumRap") ?: ""
        tenKhuVuc = intent.getStringExtra("tenKhuVuc") ?: ""
        tenQuan = intent.getStringExtra("tenQuan") ?: ""
        /*
        binding.txtTenPhim.text =
    intent.getStringExtra(
        "tenPhim"
    ) ?: "Lịch chiếu phim"
         */

        setupRecycler()

        setupNgayRecycler()

        loadNgay()
    }

    private fun setupRecycler() {

        lichChieuAdapter =
            LichChieuAdapter(dsCumRap)

        binding.rcvLichChieu.layoutManager =
            LinearLayoutManager(this)

        binding.rcvLichChieu.adapter =
            lichChieuAdapter
    }

    private fun setupNgayRecycler() {

        ngayAdapter =
            NgayChieuAdapter(
                dsNgay
            ) { ngay ->

                dsNgay.forEach {
                    it.duocChon = false
                }

                ngay.duocChon = true

                ngayDangChon = ngay.ngay

                ngayAdapter.notifyDataSetChanged()

                loadLichChieu()
            }

        binding.rcvNgay.layoutManager =
            LinearLayoutManager(
                this,
                LinearLayoutManager.HORIZONTAL,
                false
            )

        binding.rcvNgay.adapter =
            ngayAdapter
    }

    private fun loadNgay() {
        /*
                val maPhim =
                    intent.getStringExtra("maPhim")
                        ?: return
                        db.collection("LichChieu")
            .whereEqualTo(
                "maPhim",
                maPhim
            )
            .get()
        */
        db.collection("LichChieu")
            .whereEqualTo("maPhim", maPhim)
            .whereEqualTo("maCumRap", maCumRap)
            .get()
            .addOnSuccessListener { result ->

                val setNgay =
                    mutableSetOf<String>()

                dsNgay.clear()

                for (doc in result) {

                    val lich =
                        doc.toObject(
                            LichChieu::class.java
                        )

                    setNgay.add(
                        lich.ngayChieu
                    )
                }

                setNgay.sorted()
                    .forEachIndexed { index, ngay ->

                        dsNgay.add(
                            NgayChieu(
                                ngay = ngay,
                                duocChon = index == 0
                            )
                        )
                    }

                if (dsNgay.isNotEmpty()) {

                    ngayDangChon =
                        dsNgay[0].ngay
                }

                ngayAdapter.notifyDataSetChanged()

                loadLichChieu()
            }
    }

    private fun loadLichChieu() {
        /*
                val maPhim =
                    intent.getStringExtra("maPhim")
                        ?: return
        */
        db.collection("LichChieu")
            .whereEqualTo("maPhim", maPhim)
            .whereEqualTo("maCumRap", maCumRap)
            .get()
            .addOnSuccessListener { result ->

                val mapCumRap =
                    mutableMapOf<String, CumRap>()

                for (doc in result) {

                    val lich =
                        doc.toObject(
                            LichChieu::class.java
                        )

                    lich.id = doc.id

                    if (
                        lich.ngayChieu
                        !=
                        ngayDangChon
                    ) {
                        continue
                    }

                    if (
                        !mapCumRap.containsKey(
                            lich.tenCumRap
                        )
                    ) {

                        mapCumRap[
                            lich.tenCumRap
                        ] =
                            CumRap(
                                tenCumRap =
                                    lich.tenCumRap
                            )
                    }

                    mapCumRap[
                        lich.tenCumRap
                    ]?.dsLichChieu?.add(
                        lich
                    )
                }

                dsCumRap.clear()

                dsCumRap.addAll(
                    mapCumRap.values
                )

                lichChieuAdapter.notifyDataSetChanged()

                if (
                    dsCumRap.isEmpty()
                ) {

                    Toast.makeText(
                        this,
                        "Không có lịch chiếu",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .addOnFailureListener {

                Toast.makeText(
                    this,
                    "Lỗi tải dữ liệu",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

}
