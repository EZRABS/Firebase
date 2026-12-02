package com.c14240128.firebase

import android.R
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.SimpleAdapter
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.c14240128.firebase.databinding.ActivityMainBinding
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    var dataProvinsi: MutableList<Map<String, String>> = ArrayList()

    lateinit var lvAdapter: SimpleAdapter

    val db = Firebase.firestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        lvAdapter = SimpleAdapter(
            this,
            dataProvinsi,
            R.layout.simple_list_item_2,
            arrayOf("Pro", "Ibu"),
            intArrayOf(R.id.text1, R.id.text2)
        )
        binding.lvData.adapter = lvAdapter
        readData(db)
        binding.btSimpan.setOnClickListener {
            val provinsi = binding.etProvinsi.text.toString()
            val ibukota = binding.etIbukota.text.toString()
            tambahData(db, provinsi, ibukota)
        }

        binding.lvData.setOnItemLongClickListener { parent, view, position, id ->
            val namaProvinsi = dataProvinsi[position]["Pro"]
            if (namaProvinsi != null) {
                db.collection("tbProvinsi")
                    .document(namaProvinsi)
                    .delete()
                    .addOnSuccessListener {
                        Log.d("Firebase", "$namaProvinsi Berhasil dihapus")
                        readData(db)
                    }
                    .addOnFailureListener {
                        Log.w("Firebase", it.message.toString())
                    }
            }
            true
        }
    }

    fun tambahData(db: FirebaseFirestore, provinsi: String, ibukota: String) {
        val dataBaru = dtProvinsi(provinsi, ibukota)
        db.collection("tbProvinsi")
            .document(dataBaru.provinsi)
            .set(dataBaru)
            .addOnSuccessListener {
                binding.etProvinsi.setText("")
                binding.etIbukota.setText("")
                Log.d("Firebase", "${dataBaru.provinsi} Berhasil ditambahkan")
                readData(db)
            }
            .addOnFailureListener {
                Log.d("Firebase", it.message.toString())
            }
    }

    fun readData(db: FirebaseFirestore) {
        db.collection("tbProvinsi").get()
            .addOnSuccessListener { result ->
                dataProvinsi.clear()
                for (item in result) {
                    val dt: MutableMap<String, String> = HashMap(2)
                    dt["Pro"] = item.data["provinsi"].toString()
                    dt["Ibu"] = item.data["ibukota"].toString()
                    dataProvinsi.add(dt)
                }
                lvAdapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                Log.d("Firebase", it.message.toString())
            }
    }
}