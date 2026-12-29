package com.scriptsmiths.karyakarsa.ui.screens.admin

import androidx.compose.ui.graphics.Color
import com.scriptsmiths.karyakarsa.ui.components.latarTopBarMerek
import com.scriptsmiths.karyakarsa.ui.components.warnaTopBarMerek
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.scriptsmiths.karyakarsa.data.local.UserEntity
import com.scriptsmiths.karyakarsa.data.local.UserWithWorkCount
import com.scriptsmiths.karyakarsa.data.model.UserRole
import com.scriptsmiths.karyakarsa.data.repository.AccountResult
import com.scriptsmiths.karyakarsa.data.repository.ValidasiAkun
import com.scriptsmiths.karyakarsa.ui.AppViewModelProvider
import com.scriptsmiths.karyakarsa.ui.components.EmptyState
import com.scriptsmiths.karyakarsa.ui.components.GenreTag
import com.scriptsmiths.karyakarsa.ui.components.KonfirmasiDialog
import com.scriptsmiths.karyakarsa.ui.components.LoadingBox
import com.scriptsmiths.karyakarsa.ui.theme.UkuranKaryaKarsa
import kotlinx.coroutines.launch

/**
 * Halaman kelola pengguna (Admin).
 *
 * CRUD akun lengkap: tambah akun baru (termasuk admin), ubah nama, nama akun, kata sandi,
 * peran, dan status aktif, serta hapus akun.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUsersScreen(
    currentUserId: String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val container = AppViewModelProvider.container(context)
    val viewModel: AdminUsersViewModel = viewModel(
        key = "admin-pengguna-${currentUserId.orEmpty()}",
        factory = AppViewModelProvider.adminUsersFactory(container, currentUserId)
    )

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val kueri by viewModel.kueri.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var formAkun by remember { mutableStateOf<UserEntity?>(null) }
    var formTerbuka by remember { mutableStateOf(false) }
    var konfirmasiHapus by remember { mutableStateOf<UserEntity?>(null) }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { pesan -> snackbarHostState.showSnackbar(pesan) }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = warnaTopBarMerek(),
                modifier = Modifier.latarTopBarMerek(),
                title = {
                    Column {
                        Text("Kelola Pengguna")
                        Text(
                            text = "${state.users.size} akun - ${state.jumlahAdmin} admin - " +
                                "${state.jumlahNonaktif} nonaktif",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    formAkun = null
                    formTerbuka = true
                },
                icon = { Icon(Icons.Filled.PersonAdd, contentDescription = null) },
                text = { Text("Tambah Akun") },
                modifier = Modifier.semantics { contentDescription = "Tambah akun baru" }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = kueri,
                onValueChange = viewModel::ubahKueri,
                placeholder = { Text("Cari nama atau nama akun") },
                singleLine = true,
                leadingIcon = {
                    Icon(imageVector = Icons.Filled.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (kueri.isNotEmpty()) {
                        IconButton(
                            onClick = { viewModel.ubahKueri("") },
                            modifier = Modifier.semantics {
                                contentDescription = "Bersihkan pencarian pengguna"
                            }
                        ) {
                            Icon(imageVector = Icons.Filled.Clear, contentDescription = null)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = UkuranKaryaKarsa.jarakTepi, vertical = 8.dp)
                    .semantics { contentDescription = "Kolom pencarian pengguna" }
            )

            when {
                state.memuat -> LoadingBox()

                state.users.isEmpty() -> EmptyState(
                    icon = Icons.Filled.SearchOff,
                    title = "Tidak ada akun yang cocok",
                    message = "Tidak ada nama atau nama akun yang memuat \"$kueri\".",
                    modifier = Modifier.fillMaxSize()
                )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = UkuranKaryaKarsa.jarakTepi,
                        end = UkuranKaryaKarsa.jarakTepi,
                        bottom = 96.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item { Spacer(Modifier.height(4.dp)) }

                    items(state.users, key = { it.id }) { item ->
                        BarisPengguna(
                            item = item,
                            akunSendiri = viewModel.akunSendiri(item.id),
                            onUbah = {
                                formAkun = item.toUser()
                                formTerbuka = true
                            },
                            onHapus = { konfirmasiHapus = item.toUser() }
                        )
                    }
                }
            }
        }
    }

    if (formTerbuka) {
        DialogFormAkun(
            awal = formAkun,
            onSimpan = { username, sandi, nama, peran, aktif ->
                val asal = formAkun
                val hasil = if (asal == null) {
                    viewModel.tambahAkun(
                        username = username,
                        password = sandi,
                        displayName = nama,
                        role = peran
                    )
                } else {
                    viewModel.ubahAkun(
                        asal = asal,
                        username = username,
                        password = sandi,
                        displayName = nama,
                        role = peran,
                        isActive = aktif
                    )
                }
                // Berhasil: tutup dialog. Ditolak: dialog tetap terbuka dan pesannya tampil di dalamnya.
                when (hasil) {
                    is AccountResult.Success -> {
                        formTerbuka = false
                        null
                    }
                    is AccountResult.Failure -> hasil.message
                }
            },
            onBatal = { formTerbuka = false }
        )
    }

    val hapus = konfirmasiHapus
    if (hapus != null) {
        KonfirmasiDialog(
            judul = "Hapus akun ${hapus.username}?",
            pesan = "Akun dihapus permanen. Karya yang pernah ia unggah tidak ikut terhapus — " +
                "karya tersebut tetap berada di katalog tanpa pemilik.",
            labelSetuju = "Hapus",
            onSetuju = {
                viewModel.hapusAkun(hapus)
                konfirmasiHapus = null
            },
            onBatal = { konfirmasiHapus = null }
        )
    }
}

@Composable
private fun BarisPengguna(
    item: UserWithWorkCount,
    akunSendiri: Boolean,
    onUbah: () -> Unit,
    onHapus: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Akun ${item.username}" }
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(21.dp))
                    .background(
                        if (item.role == UserRole.ADMIN) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.displayName.trim().take(1).uppercase().ifEmpty { "K" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Nama menyusut dengan elipsis lebih dulu; penanda "akun ini" tidak boleh patah baris.
                    Text(
                        text = item.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (akunSendiri) {
                        Spacer(Modifier.width(6.dp))
                        Box(modifier = Modifier.wrapContentWidth(unbounded = true)) {
                            GenreTag(label = "akun ini", highlight = true)
                        }
                    }
                }
                Text(
                    text = "@${item.username}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GenreTag(
                        label = item.role.label,
                        highlight = item.role == UserRole.ADMIN
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (item.isActive) "Aktif" else "Nonaktif",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (item.isActive) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${item.workCount} karya",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(
                onClick = onUbah,
                modifier = Modifier.semantics {
                    contentDescription = "Ubah akun ${item.username}"
                }
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(
                onClick = onHapus,
                enabled = !akunSendiri,
                modifier = Modifier.semantics {
                    contentDescription = "Hapus akun ${item.username}"
                }
            ) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = null,
                    tint = if (akunSendiri) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.error
                    }
                )
            }
        }
    }
}

/**
 * Dialog formulir akun.
 *
 * [awal] null berarti menambah akun baru. Saat menyunting, kolom kata sandi dibiarkan kosong
 * dan hanya diisi bila admin memang ingin menggantinya.
 *
 * [onSimpan] mengembalikan null bila berhasil (pemanggil menutup dialog) atau pesan penolakan
 * dari server/repositori. Pesan itu ditampilkan di dalam dialog sehingga isian tidak hilang.
 */
@Composable
private fun DialogFormAkun(
    awal: UserEntity?,
    onSimpan: suspend (String, String, String, UserRole, Boolean) -> String?,
    onBatal: () -> Unit
) {
    var nama by remember { mutableStateOf(awal?.displayName.orEmpty()) }
    var username by remember { mutableStateOf(awal?.username.orEmpty()) }
    var sandi by remember { mutableStateOf("") }
    var peran by remember { mutableStateOf(awal?.role ?: UserRole.USER) }
    var aktif by remember { mutableStateOf(awal?.isActive ?: true) }
    var galat by remember { mutableStateOf<String?>(null) }
    var memproses by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = { if (!memproses) onBatal() },
        title = { Text(if (awal == null) "Tambah akun" else "Ubah akun") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it; galat = null },
                    label = { Text("Nama tampilan") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Kolom nama tampilan akun" }
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it.trim().lowercase(); galat = null },
                    label = { Text("Nama akun") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Kolom nama akun" }
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = sandi,
                    onValueChange = { sandi = it; galat = null },
                    label = {
                        Text(
                            if (awal == null) {
                                "Kata sandi"
                            } else {
                                "Kata sandi baru (opsional)"
                            }
                        )
                    },
                    singleLine = true,
                    supportingText = {
                        Text(
                            if (awal == null) {
                                "Minimal ${ValidasiAkun.MIN_SANDI} karakter"
                            } else {
                                "Biarkan kosong bila tidak diganti"
                            }
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Kolom kata sandi akun" }
                )
                Spacer(Modifier.height(12.dp))
                Text(text = "Peran", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    UserRole.entries.forEach { pilihan ->
                        FilterChip(
                            selected = peran == pilihan,
                            onClick = { peran = pilihan },
                            label = { Text(pilihan.label) },
                            modifier = Modifier.semantics {
                                contentDescription = "Pilih peran ${pilihan.label}"
                            }
                        )
                    }
                }
                galat?.let {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.semantics { contentDescription = "Pesan kesalahan form akun" }
                    )
                }
                if (awal != null) {
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Akun aktif", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "Akun nonaktif tidak dapat masuk",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = aktif,
                            onCheckedChange = { aktif = it },
                            modifier = Modifier.semantics {
                                contentDescription = "Saklar akun aktif"
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    memproses = true
                    scope.launch {
                        galat = onSimpan(username, sandi, nama, peran, aktif)
                        memproses = false
                    }
                },
                enabled = !memproses,
                modifier = Modifier.semantics { contentDescription = "Simpan akun" }
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onBatal, enabled = !memproses) { Text("Batal") }
        }
    )
}
