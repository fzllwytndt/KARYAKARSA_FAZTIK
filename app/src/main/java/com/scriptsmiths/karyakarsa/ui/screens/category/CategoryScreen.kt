package com.scriptsmiths.karyakarsa.ui.screens.category

import com.scriptsmiths.karyakarsa.ui.components.klikBerskala
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.scriptsmiths.karyakarsa.data.model.Genre
import com.scriptsmiths.karyakarsa.ui.AppViewModelProvider
import com.scriptsmiths.karyakarsa.ui.components.EmptyState
import com.scriptsmiths.karyakarsa.ui.components.WorkRowCard
import com.scriptsmiths.karyakarsa.ui.theme.PasanganCover
import com.scriptsmiths.karyakarsa.ui.theme.UkuranKaryaKarsa

/** Halaman Kategori: menampilkan seluruh genre beserta jumlah karyanya. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryScreen(
    onBack: () -> Unit,
    onGenreClick: (Genre) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val container = AppViewModelProvider.container(context)
    val viewModel: CategoryViewModel =
        viewModel(factory = AppViewModelProvider.categoryFactory(container))
    val genreCounts by viewModel.genreCounts.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Kategori & Genre") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(UkuranKaryaKarsa.jarakTepi),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(genreCounts, key = { it.genre.name }) { hitungan ->
                KartuGenre(
                    genre = hitungan.genre,
                    total = hitungan.total,
                    onClick = { onGenreClick(hitungan.genre) }
                )
            }
        }
    }
}

@Composable
private fun KartuGenre(genre: Genre, total: Int, onClick: () -> Unit) {
    val pasangan = PasanganCover[genre.ordinal % PasanganCover.size]

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp)
            .clip(RoundedCornerShape(UkuranKaryaKarsa.sudutKartu))
            .background(Brush.linearGradient(listOf(pasangan.first, pasangan.second)))
            .klikBerskala(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        ) {
            Text(
                text = genre.label,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "$total karya",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}

/** Halaman daftar karya pada satu genre. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenreScreen(
    genre: Genre,
    onBack: () -> Unit,
    onWorkClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val container = AppViewModelProvider.container(context)
    val viewModel: GenreViewModel = viewModel(
        key = "genre-${genre.name}",
        factory = AppViewModelProvider.genreFactory(container, genre)
    )
    val works by viewModel.works.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Genre ${genre.label}")
                        Text(
                            text = "${works.size} karya",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { padding ->
        if (works.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                EmptyState(
                    icon = Icons.Filled.SearchOff,
                    title = "Belum ada karya",
                    message = "Genre ${genre.label} belum memiliki karya pada katalog ini."
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(UkuranKaryaKarsa.jarakTepi),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(works, key = { it.id }) { work ->
                    WorkRowCard(work = work, onClick = { onWorkClick(work.id) })
                }
            }
        }
    }
}
