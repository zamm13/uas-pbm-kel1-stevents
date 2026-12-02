package com.kelompok1.stevents.ui.navigation

object SteventsRoutes {
    const val MINGGU_INI = "minggu_ini"
    const val KALENDER = "kalender"
    const val PENGATURAN = "pengaturan"
    const val DETAIL = "detail/{agendaId}/{tanggalKejadian}"
    const val FORM_TAMBAH = "form/tambah"
    const val FORM_UBAH = "form/ubah/{agendaId}"

    fun detail(agendaId: Long, tanggalKejadian: String): String =
        "detail/$agendaId/$tanggalKejadian"

    fun formUbah(agendaId: Long): String = "form/ubah/$agendaId"
}
