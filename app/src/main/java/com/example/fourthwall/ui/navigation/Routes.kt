package com.example.fourthwall.ui.navigation

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val GENRE = "genre"

    const val MANHWA = "manhwa"

    const val MANHWA_DETAIL = "manhwa/{id}"
    fun manhwaDetail(id: Int) = "manhwa/$id"

    // status opsional: filter awal daftar progres (Reading atau Completed dari Home).
    const val PROGRES = "progres?status={status}"
    fun progres(status: String? = null) =
        if (status == null) "progres" else "progres?status=$status"

    const val PROGRES_DETAIL = "progres/manhwa/{manhwaId}"
    fun progresDetail(manhwaId: Int) = "progres/manhwa/$manhwaId"

    const val CATATAN = "catatan"
}