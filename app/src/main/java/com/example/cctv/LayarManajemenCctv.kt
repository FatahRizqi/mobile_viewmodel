package com.example.cctv

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ItemKamera(cctv: PerangkatCctv) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(if (cctv.isAktif) Color.Green else Color.Red)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = cctv.namaKamera, fontWeight = FontWeight.Bold)
                Text(text = "Lokasi: ${cctv.lokasi}", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarManajemenCctv(viewModel: CctvViewModel = viewModel()) {
    val daftarKamera by viewModel.listCctv.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manajemen CCTV", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        // --- INI TAMBAHAN BARUNYA: TOMBOL TAMBAH DATA ---
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    // Saat dipencet, otomatis kirim data ini ke Firebase
                    viewModel.tambahCctvBaru(
                        nama = "Kamera-${(10..99).random()}", // Nama acak biar beda-beda
                        lokasi = "Lokasi Test",
                        isAktif = true
                    )
                },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Text(text = "+", color = MaterialTheme.colorScheme.onPrimary)
            }
        }
        // ------------------------------------------------
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            items(daftarKamera) { kamera ->
                ItemKamera(cctv = kamera)
            }
        }
    }
}