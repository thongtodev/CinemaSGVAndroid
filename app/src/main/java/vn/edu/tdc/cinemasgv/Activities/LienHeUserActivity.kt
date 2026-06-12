package vn.edu.tdc.cinemasgv.Activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import vn.edu.tdc.cinemasgv.Adapters.LienHeUserAdapter
import vn.edu.tdc.cinemasgv.Models.LienHe
import vn.edu.tdc.cinemasgv.R
import vn.edu.tdc.cinemasgv.databinding.LienheUserLayoutBinding
import kotlin.jvm.java

class LienHeUserActivity : AppCompatActivity() {

    private lateinit var binding: LienheUserLayoutBinding
    private val db = FirebaseFirestore.getInstance()
    private val ds = mutableListOf<LienHe>()
    private lateinit var adapter: LienHeUserAdapter
    private var sdt: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LienheUserLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnGui.setOnClickListener {
            guiLienHe()
        }
        binding.btnBack.setOnClickListener {
            finish()
        }
    }
    override fun onResume() {
        super.onResume()
        val pref = getSharedPreferences("USER", MODE_PRIVATE)
        sdt = pref.getString("PHONE", "") ?: ""
        setupRecycler()
        loadLienHe()
    }
    private fun setupRecycler() {

        adapter = LienHeUserAdapter(ds) { item ->

            val intent = Intent(
                this,
                PhanHoiChoUserActivity::class.java
            )
            // truyền ID document liên hệ
            intent.putExtra("userID", item.id)
            startActivity(intent)
        }

        binding.rcvLienHe.layoutManager = LinearLayoutManager(this)
        binding.rcvLienHe.adapter = adapter
    }

    private fun loadLienHe() {
        val currentUserId = sdt
        db.collection("LienHe")
            .whereEqualTo("userID", currentUserId)
            .get()
            .addOnSuccessListener { result ->
                ds.clear()
                for (doc in result) {
                    val item = doc.toObject(LienHe::class.java)
                    item.id = doc.id
                    ds.add(item)
                }
                adapter.notifyDataSetChanged()
            }
    }

    private fun guiLienHe() {

        val tieuDe = binding.edtTieuDe.text.toString().trim()

        val noiDung = binding.edtNoiDung.text.toString().trim()

        if (tieuDe.isEmpty()) {
            toast("Nhập tiêu đề")
            return
        }

        if (noiDung.isEmpty()) {
            toast("Nhập nội dung")
            return
        }

        val currentUserId = sdt

        val data = hashMapOf(
            "userID" to currentUserId,
            "tieuDe" to tieuDe,
            "noiDung" to noiDung,
            "adminTraLoi" to "",
            "trangThai" to false,
            "thoiGian" to Timestamp.now()
        )

        db.collection("LienHe")
            .add(data)
            .addOnSuccessListener {
                toast("Gửi thành công")
                binding.edtTieuDe.text?.clear()
                binding.edtNoiDung.text?.clear()
                loadLienHe()
            }
            .addOnFailureListener {
                toast("Gửi thất bại")
            }
    }

    private fun toast(msg: String) {

        Toast.makeText(
            this,
            msg,
            Toast.LENGTH_SHORT).show()
    }
}
