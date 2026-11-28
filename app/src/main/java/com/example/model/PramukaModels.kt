package com.example.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

enum class UserLevel(val label: String, val isPembina: Boolean) {
    SIAGA("Siaga", false),
    PENGGALANG("Penggalang", false),
    PENEGAK("Penegak", false),
    PANDEGA("Pandega", false),
    PEMBINA("Pembina", true),
    PEMBINA_PENDAMPING("Pembina Pendamping", true);

    fun dynamicGreeting(fullName: String): String {
        val cleanName = fullName.trim().ifBlank { "Pramuka" }
        return if (isPembina) {
            "Halo Kakak, $cleanName!"
        } else {
            "Halo Adik, $cleanName!"
        }
    }

    companion object {
        fun fromLabel(label: String): UserLevel {
            return entries.firstOrNull { it.label.equals(label.trim(), ignoreCase = true) } ?: SIAGA
        }

        val allLabels: List<String> = entries.map { it.label }
        val targetFilterLabels: List<String> = listOf("Semua") + entries.map { it.label }
    }
}

@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val school: String = "",
    val gudep: String = "",
    val userLevel: String = UserLevel.SIAGA.label,
    val phoneNumber: String? = null,
    val photoBase64: String? = null,
    @get:PropertyName("isRegistered")
    @field:PropertyName("isRegistered")
    val isRegistered: Boolean = false,
    val adminAccess: Boolean = false,
    val adminAccessExpireDate: Timestamp? = null,
    val adsRemoved: Boolean = false,
    val websiteUrl: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val levelEnum: UserLevel
        get() = UserLevel.fromLabel(userLevel)

    val effectiveWebsiteUrl: String
        get() = websiteUrl?.trim()?.takeIf { it.startsWith("http://") || it.startsWith("https://") }
            ?: DEFAULT_WEBSITE_URL

    fun isAdminAccessCurrentlyActive(nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (!adminAccess) return false
        if (adsRemoved) return true
        val expireAt = adminAccessExpireDate ?: return true
        return expireAt.toDate().time > nowMillis
    }

    fun isAdminAccessExpired(nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (!adminAccess || adsRemoved) return false
        val expireAt = adminAccessExpireDate ?: return false
        return expireAt.toDate().time <= nowMillis
    }

    fun formattedAdminExpireDate(): String {
        if (adsRemoved) return "Permanen (Bebas Iklan)"
        val expireAt = adminAccessExpireDate ?: return if (adminAccess) "Aktif" else "-"
        val formatter = java.text.SimpleDateFormat("dd MMM yyyy, HH:mm", java.util.Locale.forLanguageTag("id-ID"))
        return formatter.format(expireAt.toDate())
    }

    companion object {
        const val DEFAULT_WEBSITE_URL = "https://gen-lang-client-0939662231.web.app"
        const val DEEP_LINK_SCHEME_URL = "pramukagaruda://app/home"
        const val REWARD_DURATION_MILLIS = 7L * 24L * 60L * 60L * 1000L
    }
}

@IgnoreExtraProperties
data class ManagedAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val school: String = "",
    val gudep: String = "",
    val userLevel: String = UserLevel.PEMBINA.label,
    val phoneNumber: String? = null,
    val email: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class AnnouncementItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subtitle: String = "",
    val badge: String = "Info",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class ScoutMaterial(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = "",
    val targetLevel: String = "Semua",
    val content: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class ScoutActivity(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val dateLabel: String = "",
    val location: String = "",
    val targetLevel: String = "Semua",
    val description: String = "",
    val joined: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class TingkatanGuide(
    val level: UserLevel,
    val ageRange: String,
    val unitName: String,
    val colorBadgeHexLabel: String,
    val requirementsSummary: List<String>
)

object ScoutCurriculumData {
    val tingkatanGuides: List<TingkatanGuide> = listOf(
        TingkatanGuide(
            level = UserLevel.SIAGA,
            ageRange = "7 - 10 Tahun",
            unitName = "Perindukan (Barung)",
            colorBadgeHexLabel = "Hijau",
            requirementsSummary = listOf(
                "Hafal Dwi Satya dan Dwi Darma Pramuka",
                "Mengetahui salam Pramuka dan penggunaan seragam Siaga",
                "Mampu membuat simpul mati dan simpul hidup",
                "Menjaga kebersihan diri dan membantu orang tua di rumah"
            )
        ),
        TingkatanGuide(
            level = UserLevel.PENGGALANG,
            ageRange = "11 - 15 Tahun",
            unitName = "Pasukan (Regu)",
            colorBadgeHexLabel = "Merah",
            requirementsSummary = listOf(
                "Menghayati Tri Satya dan Dasa Darma Pramuka",
                "Menguasai sandi Morse, Semaphore, dan tali-temali pionering",
                "Mampu membaca kompas bidik dan peta pita sederhana",
                "Memiliki minimal 5 TKK Wajib dan ikut serta dalam perkemahan"
            )
        ),
        TingkatanGuide(
            level = UserLevel.PENEGAK,
            ageRange = "16 - 20 Tahun",
            unitName = "Ambalan (Sangga)",
            colorBadgeHexLabel = "Kuning",
            requirementsSummary = listOf(
                "Menjadi teladan Tri Satya dan Dasa Darma di sekolah & masyarakat",
                "Menyelesaikan SKU Penegak Bantara dan Laksana",
                "Merancang dan memimpin proyek bakti sosial kemasyarakatan",
                "Menguasai keterampilan P3K, navigasi darat, dan manajemen kegiatan"
            )
        ),
        TingkatanGuide(
            level = UserLevel.PANDEGA,
            ageRange = "21 - 25 Tahun",
            unitName = "Racana (Reka)",
            colorBadgeHexLabel = "Coklat",
            requirementsSummary = listOf(
                "Memimpin penelitian, pengabdian, dan pengembangan Gugus Depan",
                "Menguasai perencanaan program kerja Racana berbasis manajemen risiko",
                "Aktif membina adik-adik Siaga, Penggalang, dan Penegak"
            )
        ),
        TingkatanGuide(
            level = UserLevel.PEMBINA,
            ageRange = "Dewasa (KMD/KML)",
            unitName = "Gugus Depan",
            colorBadgeHexLabel = "Ungu / Coklat",
            requirementsSummary = listOf(
                "Lulus Kursus Pembina Pramuka Mahir Tingkat Dasar (KMD)",
                "Membina satuan Siaga/Penggalang/Penegak secara berkala",
                "Menilai pencapaian SKU, SKK, dan SPG Pramuka Garuda"
            )
        ),
        TingkatanGuide(
            level = UserLevel.PEMBINA_PENDAMPING,
            ageRange = "Dewasa Pendamping",
            unitName = "Gugus Depan",
            colorBadgeHexLabel = "Coklat",
            requirementsSummary = listOf(
                "Mendampingi Pembina Satuan dalam latihan mingguan dan perkemahan",
                "Mengelola administrasi anggota, absensi, dan logistik regu/sangga",
                "Memastikan keamanan dan keselamatan kegiatan lapangan"
            )
        )
    )

    val defaultAnnouncements = listOf(
        Triple(
            "Seleksi Pramuka Garuda Kwarcab 2026",
            "Lengkapi portofolio SKU, SKK, dan surat keterangan aktif Gugus Depan sebelum 30 November.",
            "Garuda"
        ),
        Triple(
            "Perkemahan Sabtu Minggu (Persami) Terpadu",
            "Latihan gabungan pionering, P3K, dan jelajah alam di Bumi Perkemahan Pangkalan.",
            "Kegiatan"
        ),
        Triple(
            "Pelatihan Sandi Morse & Semaphore Digital",
            "Gunakan menu Tools di Beranda untuk berlatih ketukan Morse dan isyarat lapangan.",
            "Latihan"
        )
    )

    val defaultMaterials = listOf(
        ScoutMaterial(
            id = "mat_tri_satya",
            title = "Tri Satya & Dasa Darma Pramuka",
            category = "Kode Kehormatan",
            targetLevel = "Semua",
            content = "Tri Satya merupakan janji kehormatan Pramuka Penggalang, Penegak, dan Pandega yang berisi tiga kesetiaan kepada Tuhan YME, NKRI, dan sesama hidup. Dasa Darma adalah sepuluh pedoman moral utama mulai dari Taqwa kepada Tuhan Yang Maha Esa hingga Suci dalam pikiran, perkataan, dan perbuatan."
        ),
        ScoutMaterial(
            id = "mat_morse",
            title = "Sandi Morse & Isyarat Peluit",
            category = "Sandi & Komunikasi",
            targetLevel = "Penggalang",
            content = "Sandi Morse menggunakan kombinasi titik (pendek: •) dan strip (panjang: —). Satu strip berdurasi tiga kali satu titik. Contoh dasar: A (•—), B (—•••), C (—•—•), S (•••), O (———). Di lapangan dapat dikirim melalui peluit, senter, atau bendera."
        ),
        ScoutMaterial(
            id = "mat_pionering",
            title = "Simpul Dasar & Pionering Tenda",
            category = "Tali-Temali",
            targetLevel = "Siaga",
            content = "Simpul Pangkal digunakan untuk mengawali dan mengakhiri ikatan pada tiang. Simpul Mati menyambung dua utas tali sama besar yang kering. Simpul Jangkar dipakai mengikat benda berbentuk cincin atau menarik balok, sedangkan Ikatan Palang menghubungkan dua tongkat bersilang 90 derajat."
        ),
        ScoutMaterial(
            id = "mat_p3k",
            title = "Pertolongan Pertama Pada Kecelakaan (P3K)",
            category = "Kesehatan Lapangan",
            targetLevel = "Penegak",
            content = "Prinsip P3K di alam terbuka: 1) Amankan lokasi dan penolong, 2) Periksa kesadaran dan pernapasan korban, 3) Hentikan perdarahan dengan tekanan langsung dan pembalut bersih, 4) Bidai bagian patah tulang melewati dua sendi sebelum evakuasi."
        ),
        ScoutMaterial(
            id = "mat_garuda",
            title = "Syarat Pramuka Garuda (SPG)",
            category = "Pramuka Garuda",
            targetLevel = "Pembina",
            content = "Pramuka Garuda adalah tingkatan tertinggi di setiap golongan. Syarat umum meliputi telah mencapai tingkatan tertinggi di golongannya (Siaga Tata, Penggalang Terap, Penegak Laksana, Pandega), memiliki tanda kecakapan khusus sesuai ketentuan, aktif membantu sesama, dan lolos uji Tim Penilai Kwartir."
        )
    )

    val defaultActivities = listOf(
        ScoutActivity(
            id = "act_persami",
            title = "Perkemahan Sabtu Minggu (Persami)",
            dateLabel = "Sabtu–Minggu, 22–23 Nov 2026",
            location = "Bumi Perkemahan Garuda",
            targetLevel = "Penggalang",
            description = "Pendirian tenda regu, lomba pionering menara pandang, api unggun, dan jelajah kompas pagi.",
            joined = false
        ),
        ScoutActivity(
            id = "act_bakti",
            title = "Bakti Lingkungan & Penanaman Pohon",
            dateLabel = "Minggu, 6 Des 2026 • 07.00 WIB",
            location = "Taman Kota & Bantaran Sungai",
            targetLevel = "Penegak",
            description = "Aksi nyata Dasa Darma ke-2: Cinta alam dan kasih sayang sesama manusia bersama Ambalan dan warga.",
            joined = false
        ),
        ScoutActivity(
            id = "act_siaga",
            title = "Pesta Siaga & Lomba Keterampilan",
            dateLabel = "Sabtu, 12 Des 2026 • 08.00 WIB",
            location = "Lapangan Utama Pangkalan",
            targetLevel = "Siaga",
            description = "Permainan edukatif Barung, sambung simpul, pengenalan rambu lalu lintas, dan pentas seni Siaga.",
            joined = false
        ),
        ScoutActivity(
            id = "act_karang_pamitran",
            title = "Karang Pamitran Pembina Gugus Depan",
            dateLabel = "Sabtu, 19 Des 2026 • 09.00 WIB",
            location = "Aula Kwartir Ranting",
            targetLevel = "Pembina",
            description = "Pertemuan koordinasi Pembina dan Pembina Pendamping membahas uji kelayakan calon Pramuka Garuda.",
            joined = false
        )
    )
}
