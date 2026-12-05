package com.example.prelova.data.session

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class ApiSessionStore(context: Context) {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val preferences = EncryptedSharedPreferences.create(
        context,
        "preelova_api_session",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun simpanToken(token: String) {
        preferences.edit()
            .putString("auth_token", token)
            .apply()
    }

    fun ambilToken(): String? {
        return preferences.getString("auth_token", null)
    }

    fun hapusToken() {
        preferences.edit()
            .remove("auth_token")
            .apply()
    }
}
