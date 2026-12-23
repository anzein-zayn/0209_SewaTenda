package com.sewatenda.repositori

import android.app.Application
import android.content.Context
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.sewatenda.apiservice.ServiceApiAuth
import com.sewatenda.apiservice.ServiceApiKategori
import com.sewatenda.apiservice.ServiceApiUnitAlat
import com.sewatenda.apiservice.ServiceApiPelanggan
import com.sewatenda.apiservice.ServiceApiTransaksi
import com.sewatenda.apiservice.ServiceApiPengembalian
import com.sewatenda.apiservice.ServiceApiLaporan
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

/**
 * Alamat server (perangkat fisik). IP Wi-Fi laptop: 192.168.1.11, port Apache: 1913.
 * Untuk emulator: http://10.0.2.2:1913/0209_API_SewaTenda/v1/
 * 127.0.0.1 di Android merujuk ke perangkat itu sendiri, bukan laptop.
 */
const val BASE_URL = "http://127.0.0.1:1913/0209_API_SewaTenda/v1/"

internal val jsonSewaTenda = Json {
    ignoreUnknownKeys = true
    isLenient = true
    coerceInputValues = true
}

/** Membaca pesan error dari body JSON API (mis. 409 "Kategori masih dipakai"). */
internal fun pesanErrorHttp(code: Int, body: String?, fallback: String): String {
    val pesan = try {
        body?.takeIf { it.isNotBlank() }
            ?.let { jsonSewaTenda.parseToJsonElement(it).jsonObject["message"]?.jsonPrimitive?.contentOrNull }
    } catch (e: Exception) {
        null
    }
    return pesan?.takeIf { it.isNotBlank() } ?: "$fallback (HTTP $code)"
}

interface ContainerApp {
    val sesiManager: SesiManager
    val repositoryAuth: RepositoryAuth
    val repositoryKategori: RepositoryKategori
    val repositoryUnitAlat: RepositoryUnitAlat
    val repositoryPelanggan: RepositoryPelanggan
    val repositoryTransaksi: RepositoryTransaksi
    val repositoryPengembalian: RepositoryPengembalian
    val repositoryLaporan: RepositoryLaporan
}

class DefaultContainerApp(context: Context) : ContainerApp {
    override val sesiManager = SesiManager(context.applicationContext)

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .addInterceptor(AuthInterceptor(sesiManager))
        .authenticator(AuthAuthenticator(sesiManager, jsonSewaTenda))
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(jsonSewaTenda.asConverterFactory("application/json".toMediaType()))
        .build()

    private val serviceAuth: ServiceApiAuth by lazy { retrofit.create(ServiceApiAuth::class.java) }
    private val serviceKategori: ServiceApiKategori by lazy {
        retrofit.create(ServiceApiKategori::class.java)
    }

    override val repositoryAuth: RepositoryAuth by lazy {
        JaringanRepositoryAuth(serviceAuth, sesiManager)
    }
    override val repositoryKategori: RepositoryKategori by lazy {
        JaringanRepositoryKategori(serviceKategori)
    }

    private val serviceUnitAlat: ServiceApiUnitAlat by lazy {
        retrofit.create(ServiceApiUnitAlat::class.java)
    }
    override val repositoryUnitAlat: RepositoryUnitAlat by lazy {
        JaringanRepositoryUnitAlat(serviceUnitAlat)
    }

    private val servicePelanggan: ServiceApiPelanggan by lazy {
        retrofit.create(ServiceApiPelanggan::class.java)
    }
    override val repositoryPelanggan: RepositoryPelanggan by lazy {
        JaringanRepositoryPelanggan(servicePelanggan)
    }

    private val serviceTransaksi: ServiceApiTransaksi by lazy {
        retrofit.create(ServiceApiTransaksi::class.java)
    }
    override val repositoryTransaksi: RepositoryTransaksi by lazy {
        JaringanRepositoryTransaksi(serviceTransaksi)
    }

    private val servicePengembalian: ServiceApiPengembalian by lazy {
        retrofit.create(ServiceApiPengembalian::class.java)
    }
    override val repositoryPengembalian: RepositoryPengembalian by lazy {
        JaringanRepositoryPengembalian(servicePengembalian)
    }

    private val serviceLaporan: ServiceApiLaporan by lazy {
        retrofit.create(ServiceApiLaporan::class.java)
    }
    override val repositoryLaporan: RepositoryLaporan by lazy {
        JaringanRepositoryLaporan(serviceLaporan)
    }
}

class SewaTendaApp : Application() {
    lateinit var container: ContainerApp
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
    }
}
