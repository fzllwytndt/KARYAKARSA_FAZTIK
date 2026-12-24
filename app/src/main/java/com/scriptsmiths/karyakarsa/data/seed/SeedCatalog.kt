package com.scriptsmiths.karyakarsa.data.seed

import com.scriptsmiths.karyakarsa.data.local.ChapterEntity
import com.scriptsmiths.karyakarsa.data.local.TransactionEntity
import com.scriptsmiths.karyakarsa.data.local.UserEntity
import com.scriptsmiths.karyakarsa.data.local.WorkEntity
import com.scriptsmiths.karyakarsa.data.model.Genre
import com.scriptsmiths.karyakarsa.data.model.TransactionType
import com.scriptsmiths.karyakarsa.data.model.UserRole
import com.scriptsmiths.karyakarsa.data.model.WorkType

/**
 * Data awal katalog KaryaKarsa Clone.
 *
 * Data ini ditulis ke Room satu kali saat aplikasi pertama dijalankan. Setelahnya seluruh
 * pencarian, filter genre, dan daftar bab dibaca dari basis data — bukan dari objek ini.
 */
internal object SeedCatalog {

    /** Saldo Kakoin awal pengguna baru pada simulasi. */
    const val SALDO_AWAL = 1_000_000

    // ----------------------------------------------------------------------------------
    // Akun bawaan
    // ----------------------------------------------------------------------------------

    /** Id akun bawaan; ditulis sebagai konstanta agar dapat dirujuk oleh data karya contoh. */
    const val ID_ADMIN = "u-admin"
    const val ID_FAZTIK = "u-faztik"
    const val ID_RICO = "u-rico"
    const val ID_SYARIF = "u-syarif"

    /** Id karya contoh milik akun pembaca bawaan. */
    const val ID_KARYA_UNGGAHAN = "k-unggahan1"

    /**
     * Akun bawaan untuk halaman masuk.
     *
     * Kata sandi ditulis apa adanya karena seluruh data aplikasi ini adalah simulasi offline
     * untuk keperluan tugas; kredensialnya juga ditampilkan di halaman masuk agar penguji
     * tidak perlu menebak. Aplikasi sungguhan wajib menyimpan kata sandi dalam bentuk hash.
     */
    fun users(now: Long): List<UserEntity> = listOf(
        UserEntity(
            id = ID_ADMIN,
            username = "admin",
            password = "admin123",
            displayName = "Admin KaryaKarsa",
            role = UserRole.ADMIN,
            isActive = true,
            createdAt = now
        ),
        UserEntity(
            id = ID_FAZTIK,
            username = "faztik",
            password = "faztik123",
            displayName = "Faizal Wiyatnodito",
            role = UserRole.USER,
            isActive = true,
            createdAt = now
        ),
        UserEntity(
            id = ID_RICO,
            username = "rico",
            password = "rico123",
            displayName = "Rico Adicahyo Nirwikoro",
            role = UserRole.USER,
            isActive = true,
            createdAt = now
        ),
        UserEntity(
            id = ID_SYARIF,
            username = "syarif",
            password = "syarif123",
            displayName = "Muhammad Syarif",
            role = UserRole.USER,
            isActive = true,
            createdAt = now
        )
    )

    /**
     * Satu karya contoh yang dimiliki akun pembaca bawaan.
     *
     * Karya ini masuk ke katalog seperti karya lain, tetapi kolom ownerId-nya terisi sehingga
     * muncul di halaman "Karya Saya" dan dapat disunting maupun dihapus oleh pemiliknya.
     */
    fun karyaUnggahan(now: Long): WorkEntity = WorkEntity(
        id = ID_KARYA_UNGGAHAN,
        title = "Kereta Pukul Enam Dua Puluh",
        author = "Faizal Wiyatnodito",
        type = WorkType.NOVEL,
        genre = Genre.SLICE_OF_LIFE,
        tagline = "Dua penulis, satu gerbong, dan jadwal kereta yang berubah.",
        synopsis = "Danu dan Ayu naik kereta yang sama setiap pagi tanpa pernah saling menyapa, " +
            "sampai sebuah buku tulis terjatuh di perhentian keempat. Cerita tentang naskah " +
            "yang tidak pernah selesai, kebiasaan kecil yang menjadi penyemangat, dan apa yang " +
            "terjadi ketika jadwal kereta dihapus dari daftar perjalanan.",
        rating = 0.0,
        readerCount = 0,
        // Satu di atas urutan rilis katalog bawaan agar tampil pada baris "Novel Terbaru".
        releaseOrder = 15,
        coverSeed = Genre.SLICE_OF_LIFE.ordinal,
        isFeatured = false,
        ownerId = ID_FAZTIK,
        createdAt = now
    )

    /** Bab karya contoh: dua bab gratis dan satu bab premium. */
    fun babKaryaUnggahan(): List<ChapterEntity> = listOf(
        ChapterEntity(
            workId = ID_KARYA_UNGGAHAN,
            chapterIndex = 1,
            title = "Gerbong Ketiga, Pintu Sebelah Kiri",
            body = NovelTeksUnggahan.b1,
            isPremium = false,
            priceKakoin = 0
        ),
        ChapterEntity(
            workId = ID_KARYA_UNGGAHAN,
            chapterIndex = 2,
            title = "Ruang Kerja Berjalan",
            body = NovelTeksUnggahan.b2,
            isPremium = false,
            priceKakoin = 0
        ),
        ChapterEntity(
            workId = ID_KARYA_UNGGAHAN,
            chapterIndex = 3,
            title = "Jadwal yang Dihapus",
            body = NovelTeksUnggahan.b3,
            isPremium = true,
            priceKakoin = 15
        )
    )

    val works: List<WorkEntity> = listOf(
        WorkEntity(
            id = "n1",
            title = "Senja di Ujung Tangga",
            author = "Anindya Prameswari",
            type = WorkType.NOVEL,
            genre = Genre.ROMANCE,
            tagline = "Dua orang, satu undakan tangga, dan senja yang jujur.",
            synopsis = "Lira selalu duduk di tangga darurat gedung Fakultas Teknik setiap pukul " +
                "lima sore — satu-satunya tempat ia bisa menangis tanpa ditanya. Sampai suatu " +
                "hari undakan favoritnya sudah terisi seorang mahasiswa yang sedang menggambar " +
                "menara air. Sebuah kisah tentang nama baik yang pernah dicabut, permintaan maaf " +
                "yang datang terlambat, dan gambar teknik yang ternyata bisa jadi surat cinta.",
            rating = 4.8,
            readerCount = 182_400,
            releaseOrder = 14,
            coverSeed = 0,
            isFeatured = true
        ),
        WorkEntity(
            id = "n2",
            title = "Penjaga Gerbang Arunika",
            author = "Raka Danuarta",
            type = WorkType.NOVEL,
            genre = Genre.FANTASY,
            tagline = "Jangan sentuh batu berukir di tengah ladang.",
            synopsis = "Setiap anak di Desa Watu Garing diajari satu hal sebelum belajar " +
                "membaca: jangan pernah menyentuh batu berukir di tengah ladang. Arka mematuhinya " +
                "selama sembilan belas tahun — sampai kabut datang dari arah yang salah dan " +
                "seekor rusa berjalan masuk ke dalam batu itu seperti masuk ke dalam air.",
            rating = 4.7,
            readerCount = 164_900,
            releaseOrder = 13,
            coverSeed = 1,
            isFeatured = true
        ),
        WorkEntity(
            id = "n3",
            title = "Kelas Terakhir Pak Wiryo",
            author = "Maria Ratri",
            type = WorkType.NOVEL,
            genre = Genre.DRAMA,
            tagline = "Seribu empat ratus pertemuan yang tidak pernah tercatat.",
            synopsis = "Tiga puluh satu tahun Pak Wiryo mengajar matematika di ruang 9C tanpa " +
                "sekali pun menaikkan suara. Ketika surat efisiensi datang dan namanya ada di " +
                "nomor satu, dua puluh delapan muridnya melakukan satu hal yang tidak diajarkan " +
                "di pelajaran mana pun: mengumpulkan bukti.",
            rating = 4.9,
            readerCount = 203_100,
            releaseOrder = 12,
            coverSeed = 6,
            isFeatured = true
        ),
        WorkEntity(
            id = "n4",
            title = "Rumah Nomor Tiga Belas",
            author = "Bagas Narendra",
            type = WorkType.NOVEL,
            genre = Genre.HORROR,
            tagline = "Dua belas rumah, satu papan nomor yang salah.",
            synopsis = "Perumahan Bukit Asri hanya punya dua belas rumah, tetapi di ujung jalan " +
                "ada plat besi bertuliskan angka tiga belas yang menempel di tiang pagar miring. " +
                "Niken tidak memedulikannya — sampai malam ketiga, pukul 02.13, ketika ketukan " +
                "datang dari dinding yang tidak ada.",
            rating = 4.6,
            readerCount = 151_300,
            releaseOrder = 11,
            coverSeed = 4,
            isFeatured = false
        ),
        WorkEntity(
            id = "n5",
            title = "Kode Sunyi Kota Lama",
            author = "Yudha Pratama",
            type = WorkType.NOVEL,
            genre = Genre.MYSTERY,
            tagline = "Dua puluh tujuh iklan baris yang digunting rapi.",
            synopsis = "Harun, pegawai arsip paling pendiam di Perpustakaan Kota Lama, membuka " +
                "kotak K-77 dan menemukan dua puluh tujuh surat kabar tahun 1967 dengan satu " +
                "iklan baris yang hilang di setiap edisi. Di tepi setiap potongan ada tinta " +
                "pulpen: nomor urut, tulisan tangan seseorang yang jelas ingin dihitung ulang.",
            rating = 4.7,
            readerCount = 138_700,
            releaseOrder = 10,
            coverSeed = 5,
            isFeatured = false
        ),
        WorkEntity(
            id = "n6",
            title = "Kopi, Hujan, dan Skripsi",
            author = "Dinda Kurnia",
            type = WorkType.NOVEL,
            genre = Genre.SLICE_OF_LIFE,
            tagline = "Kopinya pahit, wifinya lambat, bonnya menyelamatkan.",
            synopsis = "Di Kedai Sepuluh Menit ada dinding penuh bon kertas berisi target harian " +
                "mahasiswa tingkat akhir. Aturannya tidak pernah ditulis, tetapi semua mematuhinya. " +
                "Kisah hangat tentang skripsi yang hilang sebelas hari, laptop yang mati total, " +
                "dan empat orang asing yang mengetik ulang bab tiga sampai pukul sebelas malam.",
            rating = 4.8,
            readerCount = 176_500,
            releaseOrder = 9,
            coverSeed = 7,
            isFeatured = false
        ),
        WorkEntity(
            id = "n7",
            title = "Tuan Kucing dan Tetangga Barunya",
            author = "Fajar Alsyad",
            type = WorkType.NOVEL,
            genre = Genre.COMEDY,
            tagline = "Kenyamanan dulu, politik kemudian.",
            synopsis = "Di Gang Mawar Nomor 4, kuasa tertinggi dipegang seekor kucing oranye " +
                "bernama Tuan Baskoro. Semuanya berjalan rapi selama enam tahun sampai rumah " +
                "nomor 6 terjual kepada seorang pria berkemeja rapi yang memasang jaring kawat " +
                "dua meter — dan lupa memperhitungkan jalur atap.",
            rating = 4.9,
            readerCount = 198_200,
            releaseOrder = 8,
            coverSeed = 3,
            isFeatured = false
        ),
        WorkEntity(
            id = "k1",
            title = "Garuda Senja",
            author = "Studio Lintang",
            type = WorkType.KOMIK,
            genre = Genre.ACTION,
            tagline = "Satu peti, satu rangka sayap, satu kurir paket.",
            synopsis = "Jingga, kurir paket berumur sembilan belas tahun, berhenti sepedanya " +
                "karena melihat isi sebuah peti bergerak. Yang ada di dalamnya bukan barang, " +
                "melainkan rangka sayap logam yang masih berdenyut — dan tiga orang berjaket abu " +
                "yang sangat ingin mengambilnya kembali.",
            rating = 4.8,
            readerCount = 221_700,
            releaseOrder = 7,
            coverSeed = 2,
            isFeatured = true
        ),
        WorkEntity(
            id = "k2",
            title = "Kedai Mie Dimensi",
            author = "ScriptSmiths Komik",
            type = WorkType.KOMIK,
            genre = Genre.COMEDY,
            tagline = "Buka 24 jam, 7 dimensi, 1 bumbu.",
            synopsis = "Pak Domo hanya ingin menjalankan kedai mie kecilnya dengan tenang. " +
                "Sayangnya, di bawah meja nomor tiga ada lubang kecil berpendar bertuliskan " +
                "'pintu masuk', dan pelanggan pertama hari itu adalah dirinya sendiri — " +
                "versi lima menit lebih muda, yang memesan mie tanpa sawi.",
            rating = 4.7,
            readerCount = 189_300,
            releaseOrder = 6,
            coverSeed = 3,
            isFeatured = false
        ),
        WorkEntity(
            id = "k3",
            title = "Lorong Belakang Sekolah",
            author = "Tim Kelam",
            type = WorkType.KOMIK,
            genre = Genre.HORROR,
            tagline = "Jalur ini ditutup sejak 1998.",
            synopsis = "Empat anggota klub jurnalistik SMA Harapan Satu masuk ke lorong sempit " +
                "di belakang sekolah yang sudah ditutup lebih dari dua puluh tahun. Di langkah " +
                "ketujuh, suara mereka berhenti bergema. Di ujung lorong, ada pintu kelas " +
                "bernomor yang tidak pernah ada di sekolah itu.",
            rating = 4.6,
            readerCount = 167_800,
            releaseOrder = 5,
            coverSeed = 4,
            isFeatured = false
        ),
        WorkEntity(
            id = "k4",
            title = "Bunga di Halte 7",
            author = "Nadia Ayu",
            type = WorkType.KOMIK,
            genre = Genre.ROMANCE,
            tagline = "Satu bangku, dua orang, satu payung yang kurang lebar.",
            synopsis = "Setiap hari ada satu tangkai bunga kertas baru tertinggal di bangku " +
                "Halte 7, dan setiap hari Bima datang lebih awal — menunggu bukan bus, " +
                "melainkan orangnya. Ketika halte itu akan digusur, keduanya menemukan alasan " +
                "untuk akhirnya berbicara.",
            rating = 4.8,
            readerCount = 205_400,
            releaseOrder = 4,
            coverSeed = 0,
            isFeatured = true
        ),
        WorkEntity(
            id = "k5",
            title = "Detektif Kampus",
            author = "Hanif Rasendriya",
            type = WorkType.KOMIK,
            genre = Genre.MYSTERY,
            tagline = "Tiga fakta di serbet kafe sudah cukup.",
            synopsis = "Naskah pemenang lomba karya ilmiah ternyata sama persis dengan naskah " +
                "tahun lalu, padahal ruang arsip terkunci dan kedua kuncinya ada di tempat. " +
                "Raras memulai dari hal yang dilewatkan semua orang: debu di gagang pintu " +
                "yang tersapu hanya di satu sisi.",
            rating = 4.7,
            readerCount = 143_600,
            releaseOrder = 3,
            coverSeed = 5,
            isFeatured = false
        ),
        WorkEntity(
            id = "k6",
            title = "Naga Kecil di Atap",
            author = "Studio Rimba",
            type = WorkType.KOMIK,
            genre = Genre.FANTASY,
            tagline = "Dilarang menjemur kerupuk di punggung naga.",
            synopsis = "Ningrum naik ke atap untuk mengambil layangan dan menemukan telur " +
                "sebesar kelapa. Yang menetas adalah naga abu seukuran kucing dengan sayap " +
                "sobek — yang tumbuh dua jengkal setiap minggu, dan ternyata satu-satunya " +
                "harapan kampung ketika sumur mengering.",
            rating = 4.9,
            readerCount = 214_900,
            releaseOrder = 2,
            coverSeed = 1,
            isFeatured = false
        ),
        WorkEntity(
            id = "k7",
            title = "Hari Libur Si Bumi",
            author = "Putri Lestari",
            type = WorkType.KOMIK,
            genre = Genre.SLICE_OF_LIFE,
            tagline = "Libur satu hari setelah 4,5 miliar tahun bekerja.",
            synopsis = "Bumi menerima surat resmi: ia mendapat libur satu hari. Masalahnya, " +
                "selama 4,5 miliar tahun ia belum pernah libur dan tidak tahu harus berbuat apa. " +
                "Ia pun memakai jas, turun ke sebuah kota kecil di dirinya sendiri, dan membeli " +
                "kopi — lalu baru menyadari rasanya datang dari tanahnya sendiri.",
            rating = 4.8,
            readerCount = 158_200,
            releaseOrder = 1,
            coverSeed = 7,
            isFeatured = false
        )
    )

    val chapters: List<ChapterEntity> = buildList {
        // ---------- Novel ----------
        addAll(
            novelChapters(
                workId = "n1",
                judul = listOf(
                    "Undakan Ketiga dari Atas",
                    "Benda yang Ditinggalkan di Tangga",
                    "Meja Pojok Perpustakaan",
                    "Pameran dan Pintu Besi Terakhir"
                ),
                isi = listOf(NovelTeksA.n1b1, NovelTeksA.n1b2, NovelTeksA.n1b3, NovelTeksA.n1b4)
            )
        )
        addAll(
            novelChapters(
                workId = "n2",
                judul = listOf(
                    "Batu Berukir di Tengah Ladang",
                    "Langit Dua Warna",
                    "Tujuh Benih Cahaya",
                    "Nama di Baris Keempat"
                ),
                isi = listOf(NovelTeksA.n2b1, NovelTeksA.n2b2, NovelTeksA.n2b3, NovelTeksA.n2b4)
            )
        )
        addAll(
            novelChapters(
                workId = "n3",
                judul = listOf(
                    "Surat Tipis di Papan Pengumuman",
                    "Dua Puluh Delapan Tanda Tangan",
                    "Koridor yang Dingin",
                    "Soal yang Tidak Ada Jawabannya"
                ),
                isi = listOf(NovelTeksA.n3b1, NovelTeksA.n3b2, NovelTeksA.n3b3, NovelTeksA.n3b4)
            )
        )
        addAll(
            novelChapters(
                workId = "n4",
                judul = listOf(
                    "Plat Besi di Tiang Miring",
                    "Cerita yang Tidak Pernah Diceritakan",
                    "Tiga Puluh Sentimeter di Bawah Tanah",
                    "Mengetuk Balik"
                ),
                isi = listOf(NovelTeksA.n4b1, NovelTeksA.n4b2, NovelTeksA.n4b3, NovelTeksA.n4b4)
            )
        )
        addAll(
            novelChapters(
                workId = "n5",
                judul = listOf(
                    "Kotak K-77",
                    "Angka yang Terlewat",
                    "Jalan Kemuning Nomor 24",
                    "Ekor Angka Tujuh"
                ),
                isi = listOf(NovelTeksB.n5b1, NovelTeksB.n5b2, NovelTeksB.n5b3, NovelTeksB.n5b4)
            )
        )
        addAll(
            novelChapters(
                workId = "n6",
                judul = listOf(
                    "Bon Pertama di Dinding",
                    "Aturan yang Tidak Pernah Ditulis",
                    "Sebelas Hari yang Hilang",
                    "Mencoret Bon Sendiri"
                ),
                isi = listOf(NovelTeksB.n6b1, NovelTeksB.n6b2, NovelTeksB.n6b3, NovelTeksB.n6b4)
            )
        )
        addAll(
            novelChapters(
                workId = "n7",
                judul = listOf(
                    "Kuasa Tertinggi Gang Mawar",
                    "Jaring Kawat Dua Meter",
                    "Jalur Atap",
                    "Notulen Rapat RT"
                ),
                isi = listOf(NovelTeksB.n7b1, NovelTeksB.n7b2, NovelTeksB.n7b3, NovelTeksB.n7b4)
            )
        )

        // ---------- Komik ----------
        addAll(
            komikChapters(
                workId = "k1",
                judul = listOf(
                    "Peti di Gang Sempit",
                    "Protokol Garuda",
                    "Senja Pertama",
                    "Kartu Akses"
                ),
                isi = listOf(KomikSkrip.k1b1, KomikSkrip.k1b2, KomikSkrip.k1b3, KomikSkrip.k1b4)
            )
        )
        addAll(
            komikChapters(
                workId = "k2",
                judul = listOf(
                    "Pelanggan Pertama",
                    "Meja Nomor Tiga",
                    "Lomba Masak Dimensi Tujuh",
                    "Satu Bumbu"
                ),
                isi = listOf(KomikSkrip.k2b1, KomikSkrip.k2b2, KomikSkrip.k2b3, KomikSkrip.k2b4)
            )
        )
        addAll(
            komikChapters(
                workId = "k3",
                judul = listOf(
                    "Langkah Ketujuh",
                    "Kelas 1-D",
                    "Absen Terakhir",
                    "Lorong yang Dibuka Kembali"
                ),
                isi = listOf(KomikSkrip.k3b1, KomikSkrip.k3b2, KomikSkrip.k3b3, KomikSkrip.k3b4)
            )
        )
        addAll(
            komikChapters(
                workId = "k4",
                judul = listOf(
                    "Payung yang Kurang Lebar",
                    "Dua Minggu Bunga Kertas",
                    "Spanduk Penggusuran",
                    "Atap Dua Kali Lebih Lebar"
                ),
                isi = listOf(KomikSkrip.k4b1, KomikSkrip.k4b2, KomikSkrip.k4b3, KomikSkrip.k4b4)
            )
        )
        addAll(
            komikChapters(
                workId = "k5",
                judul = listOf(
                    "Debu di Gagang Pintu",
                    "Delapan Puluh Enam Nama",
                    "Tas yang Terlalu Besar",
                    "Kasus 015"
                ),
                isi = listOf(KomikSkrip.k5b1, KomikSkrip.k5b2, KomikSkrip.k5b3, KomikSkrip.k5b4)
            )
        )
        addAll(
            komikChapters(
                workId = "k6",
                judul = listOf(
                    "Telur Sebesar Kelapa",
                    "Dua Jengkal Setiap Minggu",
                    "Pemanggil Awan",
                    "Rumah Genting"
                ),
                isi = listOf(KomikSkrip.k6b1, KomikSkrip.k6b2, KomikSkrip.k6b3, KomikSkrip.k6b4)
            )
        )
        addAll(
            komikChapters(
                workId = "k7",
                judul = listOf(
                    "Surat Libur",
                    "Pasar Pagi",
                    "Bukit Kecil",
                    "Rotasi Dikembalikan"
                ),
                isi = listOf(KomikSkrip.k7b1, KomikSkrip.k7b2, KomikSkrip.k7b3, KomikSkrip.k7b4)
            )
        )
    }

    /**
     * Riwayat transaksi contoh (dummy) agar halaman Kakoin tidak kosong saat pertama dibuka.
     * [now] dipakai supaya tanggalnya relatif terhadap waktu pemasangan aplikasi.
     */
    fun dummyTransactions(now: Long): List<TransactionEntity> {
        val sehari = 24L * 60 * 60 * 1000
        return listOf(
            TransactionEntity(
                type = TransactionType.BONUS,
                amount = 1_000_000,
                description = "Bonus saldo awal pengguna baru",
                createdAt = now - 6 * sehari
            ),
            TransactionEntity(
                type = TransactionType.TOPUP,
                amount = 50,
                description = "Pembelian paket Hemat (simulasi)",
                createdAt = now - 4 * sehari
            ),
            TransactionEntity(
                type = TransactionType.SPEND,
                amount = -20,
                description = "Buka bab premium: Garuda Senja — Bab 3",
                createdAt = now - 3 * sehari
            ),
            TransactionEntity(
                type = TransactionType.SPEND,
                amount = -10,
                description = "Dukungan untuk kreator Nadia Ayu",
                createdAt = now - sehari
            )
        )
    }

    /**
     * Membuat empat bab novel: dua bab pertama gratis, dua bab terakhir premium.
     * Pola ini dipilih agar alur pembelian Kakoin selalu dapat diuji pada setiap karya.
     */
    private fun novelChapters(
        workId: String,
        judul: List<String>,
        isi: List<String>
    ): List<ChapterEntity> = judul.indices.map { i ->
        val premium = i >= 2
        ChapterEntity(
            workId = workId,
            chapterIndex = i + 1,
            title = judul[i],
            body = isi[i],
            isPremium = premium,
            priceKakoin = if (premium) 20 else 0
        )
    }

    /** Membuat empat bab komik: tiga bab gratis, bab terakhir premium. */
    private fun komikChapters(
        workId: String,
        judul: List<String>,
        isi: List<String>
    ): List<ChapterEntity> = judul.indices.map { i ->
        val premium = i == judul.lastIndex
        ChapterEntity(
            workId = workId,
            chapterIndex = i + 1,
            title = judul[i],
            body = isi[i],
            isPremium = premium,
            priceKakoin = if (premium) 15 else 0
        )
    }
}
