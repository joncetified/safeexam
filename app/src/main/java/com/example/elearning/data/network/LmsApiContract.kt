package com.example.elearning.data.network

data class LmsEndpoint(
    val title: String,
    val description: String,
    val endpoint: String,
    val status: String,
)

object LmsApiContract {
    const val BASE_URL = "https://elsph.permataharapanku.sch.id"
    private const val TOKEN_PATH = "/login/token.php"
    private const val REST_PATH = "/webservice/rest/server.php"

    val endpoints = listOf(
        LmsEndpoint(
            title = "Autentikasi & session",
            description = "Menerima username/password lalu menukar token sesi untuk aplikasi mobile.",
            endpoint = "$BASE_URL$TOKEN_PATH",
            status = "Kontrak siap",
        ),
        LmsEndpoint(
            title = "Informasi situs",
            description = "Memuat identitas portal, user aktif, role, dan preferensi awal dashboard.",
            endpoint = "$BASE_URL$REST_PATH?wsfunction=core_webservice_get_site_info",
            status = "Kontrak siap",
        ),
        LmsEndpoint(
            title = "Daftar kursus pengguna",
            description = "Menarik semua kursus yang diikuti siswa beserta progres dan ringkasan enrolment.",
            endpoint = "$BASE_URL$REST_PATH?wsfunction=core_enrol_get_users_courses",
            status = "Struktur lokal siap",
        ),
        LmsEndpoint(
            title = "Konten kursus",
            description = "Menyinkronkan section, file, modul, dan materi pada tiap kelas.",
            endpoint = "$BASE_URL$REST_PATH?wsfunction=core_course_get_contents",
            status = "Struktur lokal siap",
        ),
        LmsEndpoint(
            title = "Tugas & submission",
            description = "Memetakan tugas, status submit, deadline, dan umpan balik guru.",
            endpoint = "$BASE_URL$REST_PATH?wsfunction=mod_assign_get_assignments",
            status = "Struktur lokal siap",
        ),
        LmsEndpoint(
            title = "Kalender akademik",
            description = "Mengambil event, jadwal live class, deadline, ujian, dan agenda sekolah.",
            endpoint = "$BASE_URL$REST_PATH?wsfunction=core_calendar_get_action_events_by_timesort",
            status = "Struktur lokal siap",
        ),
        LmsEndpoint(
            title = "Pesan & komunikasi",
            description = "Memuat conversation, inbox kelas, dan notifikasi pesan belum dibaca.",
            endpoint = "$BASE_URL$REST_PATH?wsfunction=core_message_get_conversations",
            status = "Struktur lokal siap",
        ),
        LmsEndpoint(
            title = "Nilai",
            description = "Menarik grade item, bobot nilai, dan rekap hasil belajar per kursus.",
            endpoint = "$BASE_URL$REST_PATH?wsfunction=gradereport_user_get_grade_items",
            status = "Struktur lokal siap",
        ),
    )
}
