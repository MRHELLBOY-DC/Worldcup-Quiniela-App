package com.example.quinielaworldcup2026.ui.navigation

object Routes {
    const val SPLASH   = "splash"
    const val LOGIN    = "login"
    const val REGISTER = "register"
    const val HOME     = "home"
    const val GROUPS   = "groups"
    const val GROUP_DETAIL  = "groups/{id}"
    const val MATCHES  = "matches"
    const val MATCH_DETAIL  = "matches/{id}"
    const val STADIUMS = "stadiums"
    const val STADIUM_DETAIL = "stadiums/{id}"
    const val PROFILE  = "profile"

    fun groupDetail(id: Int)   = "groups/$id"
    fun matchDetail(id: Int)   = "matches/$id"
    fun stadiumDetail(id: Int) = "stadiums/$id"
}