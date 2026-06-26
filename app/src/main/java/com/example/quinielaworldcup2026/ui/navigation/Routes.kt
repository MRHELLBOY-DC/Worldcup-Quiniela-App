package com.example.quinielaworldcup2026.ui.navigation

object Routes {
    const val SPLASH   = "splash"
    const val LOGIN    = "login"
    const val REGISTER = "register"
    const val HOME     = "home"
    const val GROUPS   = "groups"
    const val GROUP_DETAIL   = "group_detail/{id}"
    const val MATCHES  = "matches"
    const val MATCH_DETAIL   = "match_detail/{id}"
    const val STADIUMS = "stadiums"
    const val STADIUM_DETAIL = "stadium_detail/{id}"
    const val PROFILE  = "profile"

    fun groupDetail(id: Int)   = "group_detail/$id"
    fun matchDetail(id: Int)   = "match_detail/$id"
    fun stadiumDetail(id: Int) = "stadium_detail/$id"
}