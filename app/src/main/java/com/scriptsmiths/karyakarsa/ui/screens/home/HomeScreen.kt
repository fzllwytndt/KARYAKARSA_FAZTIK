package com.scriptsmiths.karyakarsa.ui.screens.home

import com.scriptsmiths.karyakarsa.ui.components.klikBerskala
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.scriptsmiths.karyakarsa.data.local.WorkEntity
import com.scriptsmiths.karyakarsa.data.model.Genre
import com.scriptsmiths.karyakarsa.ui.AppViewModelProvider
import com.scriptsmiths.karyakarsa.ui.components.ContinueReadingCard
import com.scriptsmiths.karyakarsa.ui.components.KakoinPill
import com.scriptsmiths.karyakarsa.ui.components.LoadingBox
import com.scriptsmiths.karyakarsa.ui.components.SectionHeader
import com.scriptsmiths.karyakarsa.ui.components.WorkCover
import com.scriptsmiths.karyakarsa.ui.components.WorkPosterCard
import com.scriptsmiths.karyakarsa.ui.theme.PasanganCover
import com.scriptsmiths.karyakarsa.ui.theme.UkuranKaryaKarsa
import androidx.compose.ui.platform.LocalContext
import kotlin.math.abs

/**
 * Halaman Beranda.
 *
 * Susunannya mengikuti pola aplikasi baca modern: sapaan + saldo, banner sorotan,
 * pintasan genre, baris "Lanjut Baca", lalu tiga baris kurasi karya.
 */
@Composable
fun HomeScreen(
    onWorkClick: (String) -> Unit,
    onGenreClick: (Genre) -> Unit,
    onSeeAllCategories: () -> Unit,
    onKakoinClick: () -> Unit,
    onKaryaSayaClick: () -> Unit,
    onContinueReading: (String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val container = AppViewModelProvider.container(context)
    val viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.homeFactory(container))
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    if (state.isLoading) {
        LoadingBox(modifier = modifier)
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            HeaderBeranda(
                nama = state.displayName,
                saldo = state.kakoinBalance,
                onKakoinClick = onKakoinClick,
                onKaryaSayaClick = onKaryaSayaClick
            )
        }

        if (state.featured.isNotEmpty()) {
            item { BannerSorotan(works = state.featured, onWorkClick = onWorkClick) }
        }

        item {
            PintasanGenre(
                genres = Genre.entries.toList(),
                onGenreClick = onGenreClick,
                onSeeAll = onSeeAllCategories
            )
        }

        if (state.continueReading.isNotEmpty()) {
            item {
                Column {
                    SectionHeader(title = "Lanjut Baca", subtitle = "Teruskan dari bab terakhir")
                    Spacer(Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = UkuranKaryaKarsa.jarakTepi),
                        horizontalArrangement = Arrangement.spacedBy(UkuranKaryaKarsa.jarakAntarKartu)
                    ) {
                        items(state.continueReading, key = { it.id }) { item ->
                            ContinueReadingCard(
                                title = item.title,
                                author = item.author,
                                coverSeed = item.coverSeed,
                                type = item.type,
                                lastChapter = item.lastChapterIndex,
                                totalChapters = item.totalChapters,
                                onClick = { onContinueReading(item.id, item.lastChapterIndex) }
                            )
                        }
                    }
                }
            }
        }

        item {
            BarisKarya(
                title = "Sedang Populer",
                subtitle = "Paling banyak dibaca minggu ini",
                works = state.popular,
                onWorkClick = onWorkClick
            )
        }

        item {
            BarisKarya(
                title = "Novel Terbaru",
                subtitle = "Rilis terbaru dari para penulis",
                works = state.newestNovels,
                onWorkClick = onWorkClick
            )
        }

        item {
            BarisKarya(
                title = "Komik Pilihan",
                subtitle = "Karya visual pilihan editor",
                works = state.newestComics,
                onWorkClick = onWorkClick
            )
        }

        item {
            CatatanProyek()
        }
    }
}

@Composable
private fun HeaderBeranda(
    nama: String,
    saldo: Int,
    onKakoinClick: () -> Unit,
    onKaryaSayaClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = UkuranKaryaKarsa.jarakTepi, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Selamat membaca,",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = nama,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        // Pintasan unggah: pengguna dapat langsung menulis karyanya dari beranda.
        IconButton(
            onClick = onKaryaSayaClick,
            modifier = Modifier.semantics { contentDescription = "Buka halaman Karya Saya" }
        ) {
            Icon(
                imageVector = Icons.Filled.CloudUpload,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        }
        KakoinPill(balance = saldo, onClick = onKakoinClick)
    }
}

/** Banner sorotan yang dapat digeser ke kiri dan kanan. */
@Composable
private fun BannerSorotan(works: List<WorkEntity>, onWorkClick: (String) -> Unit) {
    val pagerState = rememberPagerState(pageCount = { works.size })

    Column {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = UkuranKaryaKarsa.jarakTepi),
            pageSpacing = 12.dp
        ) { halaman ->
            val work = works[halaman]
            val pasangan = PasanganCover[abs(work.coverSeed) % PasanganCover.size]

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
                    .clip(RoundedCornerShape(UkuranKaryaKarsa.sudutKartu))
                    .klikBerskala { onWorkClick(work.id) },
                color = MaterialTheme.colorScheme.surface
            ) {
                Box(
                    modifier = Modifier.background(
                        Brush.horizontalGradient(listOf(pasangan.second, pasangan.first))
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "SOROTAN",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f),
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = work.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = work.tagline,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "${work.type.label} · ${work.genre.label} · ${work.author}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        WorkCover(
                            title = work.title,
                            coverSeed = work.coverSeed,
                            type = work.type,
                            width = 92.dp,
                            height = 132.dp,
                            showTitle = false
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(works.size) { indeks ->
                val aktif = pagerState.currentPage == indeks
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(if (aktif) 8.dp else 6.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            if (aktif) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline
                            }
                        )
                )
            }
        }
    }
}

@Composable
private fun PintasanGenre(
    genres: List<Genre>,
    onGenreClick: (Genre) -> Unit,
    onSeeAll: () -> Unit
) {
    Column {
        SectionHeader(
            title = "Jelajahi Genre",
            actionLabel = "Semua kategori",
            onActionClick = onSeeAll
        )
        Spacer(Modifier.height(10.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = UkuranKaryaKarsa.jarakTepi),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(genres) { genre ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.klikBerskala { onGenreClick(genre) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(
                                    PasanganCover[genre.ordinal % PasanganCover.size].first
                                )
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = genre.label,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BarisKarya(
    title: String,
    subtitle: String,
    works: List<WorkEntity>,
    onWorkClick: (String) -> Unit
) {
    if (works.isEmpty()) return

    Column {
        SectionHeader(title = title, subtitle = subtitle)
        Spacer(Modifier.height(10.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = UkuranKaryaKarsa.jarakTepi),
            horizontalArrangement = Arrangement.spacedBy(UkuranKaryaKarsa.jarakAntarKartu)
        ) {
            items(works, key = { it.id }) { work ->
                WorkPosterCard(work = work, onClick = { onWorkClick(work.id) })
            }
        }
    }
}

/** Catatan kecil di bagian bawah beranda sebagai penanda proyek kuliah. */
@Composable
private fun CatatanProyek() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = UkuranKaryaKarsa.jarakTepi),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.Icon(
                    imageVector = Icons.Filled.Circle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(9.dp)
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = "Tentang aplikasi ini",
                    style = MaterialTheme.typography.titleSmall
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "KARYAKARSA FAZTIK adalah replika pembelajaran untuk tugas mata kuliah " +
                    "pengujian aplikasi mobile. Seluruh karya, cover, dan transaksi di dalamnya " +
                    "adalah data contoh buatan Kelompok 10 — ScriptSmiths.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
