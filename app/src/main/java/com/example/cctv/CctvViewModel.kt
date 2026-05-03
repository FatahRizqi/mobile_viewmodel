package com.example.cctv

import android.util.Log
import androidx.lifecycle.ViewModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CctvViewModel : ViewModel() {

    private val _listCctv = MutableStateFlow<List<PerangkatCctv>>(emptyList())
    val listCctv: StateFlow<List<PerangkatCctv>> = _listCctv.asStateFlow()

    // 1. Membuat jembatan langsung ke tabel "cctv" di Firebase
    private val databaseRef = FirebaseDatabase.getInstance().getReference("cctv")

    init {
        // Begitu aplikasi dibuka, langsung jalankan fungsi ambil data
        ambilDataDariFirebase()
    }

    // 2. Fungsi untuk MEMBACA data secara Real-Time
    private fun ambilDataDariFirebase() {
        databaseRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val daftarBaru = mutableListOf<PerangkatCctv>()

                // Looping semua data yang ada di tabel "cctv"
                for (itemSnapshot in snapshot.children) {
                    // Cocokkan data Firebase dengan bentuk Data Class kita
                    val cctv = itemSnapshot.getValue(PerangkatCctv::class.java)
                    if (cctv != null) {
                        daftarBaru.add(cctv)
                    }
                }

                // Masukkan data dari internet ke dalam UI LazyColumn
                _listCctv.value = daftarBaru
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("CctvViewModel", "Yah, gagal ambil data: ${error.message}")
            }
        })
    }

    // 3. Fungsi untuk MENAMBAH data ke Firebase (Akan kita pakai nanti untuk tombol Tambah)
    fun tambahCctvBaru(nama: String, lokasi: String, isAktif: Boolean) {
        val idBaru = databaseRef.push().key // Bikin ID acak otomatis

        if (idBaru != null) {
            val cctvBaru = PerangkatCctv(idBaru, nama, lokasi, isAktif)

            // Simpan ke Firebase
            databaseRef.child(idBaru).setValue(cctvBaru)
                .addOnSuccessListener {
                    Log.d("CctvViewModel", "Sukses nambah CCTV!")
                }
                .addOnFailureListener {
                    Log.e("CctvViewModel", "Gagal nambah CCTV")
                }
        }
    }
}