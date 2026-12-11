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
}