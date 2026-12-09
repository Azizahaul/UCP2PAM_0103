// Menentukan lokasi package (folder) tempat file SessionManager ini disimpan
package com.example.ternakku.local


// Mengimpor Context Android untuk mengakses penyimpanan lokal aplikasi
import android.content.Context
// Mengimpor class DataStore untuk menyimpan data secara asinkron dan persisten
import androidx.datastore.core.DataStore
// Mengimpor tipe data Preferences (pasangan key-value) untuk DataStore
import androidx.datastore.preferences.core.Preferences
// Mengimpor fungsi edit untuk mengubah/menulis data ke dalam DataStore
import androidx.datastore.preferences.core.edit
// Mengimpor fungsi stringPreferencesKey untuk membuat kunci (key) bertipe String di DataStore
import androidx.datastore.preferences.core.stringPreferencesKey
// Mengimpor delegate preferencesDataStore untuk menginisialisasi instance DataStore pada Context
import androidx.datastore.preferences.preferencesDataStore
// Mengimpor Flow dari Coroutines untuk memantau perubahan data secara reaktif/real-time
import kotlinx.coroutines.flow.Flow
// Mengimpor fungsi first() untuk mengambil satu nilai pertama dari Flow secara langsung
import kotlinx.coroutines.flow.first
// Mengimpor fungsi map untuk mengubah/mengambil data tertentu dari aliran Flow
import kotlinx.coroutines.flow.map

// Membuat properti ekstensi dataStore pada Context dengan nama file penyimpanan lokal "ternakku_session"
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ternakku_session")

// Mendefinisikan class SessionManager untuk mengelola sesi login pengguna (token, userId, username)
class SessionManager(private val context: Context) {

    // Blok companion object untuk menyimpan konstanta kunci (key) yang dipakai bersama di dalam class ini
    companion object {
        // Kunci untuk menyimpan dan membaca token JWT
        private val TOKEN_KEY = stringPreferencesKey("jwt_token")
        // Kunci untuk menyimpan dan membaca ID pengguna
        private val USER_ID_KEY = stringPreferencesKey("user_id")
        // Kunci untuk menyimpan dan membaca nama pengguna (username)
        private val USERNAME_KEY = stringPreferencesKey("username")
    }

    // Aliran data (Flow) yang memantau nilai token JWT secara otomatis (mengembalikan null jika belum login)
    val tokenFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        // Mengambil nilai token berdasarkan TOKEN_KEY
        preferences[TOKEN_KEY]
    }

    // Aliran data (Flow) yang memantau nilai username secara otomatis (mengembalikan null jika belum tersimpan)
    val usernameFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        // Mengambil nilai username berdasarkan USERNAME_KEY
        preferences[USERNAME_KEY]
    }

    // Fungsi suspend (berjalan di coroutine) untuk menyimpan data sesi setelah pengguna berhasil login
    suspend fun saveSession(token: String, userId: String, username: String) {
        // Membuka transaksi edit pada DataStore
        context.dataStore.edit { preferences ->
            // Menyimpan token JWT ke TOKEN_KEY
            preferences[TOKEN_KEY] = token
            // Menyimpan ID pengguna ke USER_ID_KEY
            preferences[USER_ID_KEY] = userId
            // Menyimpan username ke USERNAME_KEY
            preferences[USERNAME_KEY] = username
        }
    }

    // Fungsi suspend untuk mengambil token JWT satu kali saja secara langsung (biasanya dipakai oleh interceptor API)
    suspend fun getToken(): String? {
        // Mengambil data dari DataStore, memetakan ke TOKEN_KEY, lalu mengambil nilai pertamanya dengan .first()
        return context.dataStore.data.map { preferences ->
            preferences[TOKEN_KEY]
        }.first()
    }

    // Fungsi suspend untuk menghapus seluruh data sesi saat pengguna melakukan Logout
    suspend fun clearSession() {
        // Membuka transaksi edit pada DataStore
        context.dataStore.edit { preferences ->
            // Menghapus semua pasangan key-value yang tersimpan di dalam DataStore
            preferences.clear()
        }
    }
}