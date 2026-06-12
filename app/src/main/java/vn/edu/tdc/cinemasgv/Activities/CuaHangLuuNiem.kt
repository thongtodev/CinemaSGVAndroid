package vn.edu.tdc.cinemasgv.Activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import vn.edu.tdc.cinemasgv.Adapters.AdapterInfoFilm
import vn.edu.tdc.cinemasgv.Adapters.AdapterLuuNiem
import vn.edu.tdc.cinemasgv.R

import vn.edu.tdc.cinemasgv.databinding.ActivityCuaHangLuuNiemBinding

class CuaHangLuuNiem : AppCompatActivity() {
    private lateinit var binding: ActivityCuaHangLuuNiemBinding
    private lateinit var adapter: AdapterLuuNiem
    private var db = FirebaseFirestore.getInstance()
    override fun onCreate(savedInstanceState: Bundle?) {


        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityCuaHangLuuNiemBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.rvLuuNiem.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        getListUuDai()
        binding.imgBack.setOnClickListener { finish() }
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
                adapter = AdapterLuuNiem(this, dsLinkAnh)
                binding.rvLuuNiem.adapter = adapter

                adapter.setOnClickListenerTinTuc(object : AdapterLuuNiem.onClickListenerTinTuc {
                    override fun onClickImage(view: View, position: Int) {
                        val idDuocChon = dsIdTinTuc[position]
                        val intent = Intent(this@CuaHangLuuNiem, ChiTietTinTuc::class.java)
                        intent.putExtra("MA_TIN_TUC", idDuocChon)
                        startActivity(intent)
                    }
                })
            }
        }
    }
}