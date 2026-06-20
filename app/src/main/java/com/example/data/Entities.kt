package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cloned_apps")
data class ClonedApp(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val type: String, // "WEB" or "LOCAL"
    val packageName: String?, // e.g. "com.facebook.katana" standard app clones
    val webUrl: String?, // e.g. "https://web.whatsapp.com"
    val customIconName: String?, // E.g. "WhatsApp", "Instagram", "Facebook", "Telegram", "Twitter", "Globe", "Android"
    val customNotes: String = "", // private space notepad
    val launchCount: Int = 0,
    val isLocked: Boolean = false,
    val createdTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "space_config")
data class SpaceConfig(
    @PrimaryKey val configKey: String,
    val configValue: String
)
