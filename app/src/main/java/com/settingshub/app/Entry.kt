package com.settingshub.app

import android.content.Intent

sealed class Entry {
    data class Header(val title: String) : Entry()
    data class Tile(
        val title: String,
        val sub: String,
        val icon: Int,
        val intents: List<Intent>
    ) : Entry()

    data class App(val label: String, val pkg: String) : Entry()
}
