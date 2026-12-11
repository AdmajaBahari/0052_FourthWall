package com.example.fourthwall.ui.navigation

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val GENRE = "genre"

    const val EXPLORE = "explore?focusSearch={focusSearch}"
    fun explore(focusSearch: Boolean = false) = "explore?focusSearch=$focusSearch"

    const val LIBRARY = "library?tab={tab}&status={status}"
    fun library(tab: Int = 0, status: String? = null): String {
        val base = "library?tab=$tab"
        return if (status == null) base else "$base&status=$status"
    }

    const val SETTINGS = "settings"

    const val MANHWA_DETAIL = "manhwa/{id}"
    fun manhwaDetail(id: Int) = "manhwa/$id"

    const val PROGRES_DETAIL = "progres/manhwa/{manhwaId}"
    fun progresDetail(manhwaId: Int) = "progres/manhwa/$manhwaId"

    const val KOLEKSI_DETAIL = "koleksi/{koleksiId}"
    fun koleksiDetail(koleksiId: Int) = "koleksi/$koleksiId"
}
