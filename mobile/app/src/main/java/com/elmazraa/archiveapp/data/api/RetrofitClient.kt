package com.elmazraa.archiveapp.data.api

import android.content.Context
import android.util.Log
import com.elmazraa.archiveapp.data.local.PreferencesManager
import com.elmazraa.archiveapp.utils.Constants
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private var prefsManager: PreferencesManager? = null

    /**
     * ✅ À appeler UNE FOIS dans MainActivity.onCreate()
     */
    fun init(context: Context) {
        if (prefsManager == null) {
            prefsManager = PreferencesManager(context.applicationContext)
            Log.d("APP", "✅ RetrofitClient initialisé")
        }
    }

    /**
     * ✅ Ajoute "Authorization: Bearer <token>" automatiquement
     * Sauf pour /auth/login (endpoint public)
     */
    private val authInterceptor = Interceptor { chain ->
        val originalRequest = chain.request()
        val url = originalRequest.url.toString()

        if (url.contains("/auth/login")) {
            return@Interceptor chain.proceed(originalRequest)
        }

        val token = try {
            runBlocking { prefsManager?.getToken() }
        } catch (e: Exception) {
            Log.e("APP", "⚠️ Erreur lecture token: ${e.message}")
            null
        }

        val request = if (!token.isNullOrBlank()) {
            Log.d("APP", "🔐 Token ajouté pour: $url")
            originalRequest.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            Log.w("APP", "⚠️ Pas de token pour: $url")
            originalRequest
        }

        chain.proceed(request)
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .client(httpClient)
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val authApi: AuthApi by lazy { retrofit.create(AuthApi::class.java) }
    val codeBarreApi: CodeBarreApi by lazy { retrofit.create(CodeBarreApi::class.java) }
    val demandeApi: DemandeApi by lazy { retrofit.create(DemandeApi::class.java) }
    val archiveApi: ArchiveApi by lazy { retrofit.create(ArchiveApi::class.java) }
    val typeArchiveApi: TypeArchiveApi by lazy { retrofit.create(TypeArchiveApi::class.java) }
    val zoneApi: ZoneApi by lazy { retrofit.create(ZoneApi::class.java) }
    val emplacementApi: EmplacementApi by lazy { retrofit.create(EmplacementApi::class.java) }
    val documentApi: DocumentApi by lazy { retrofit.create(DocumentApi::class.java) }
    val notificationApi: NotificationApi by lazy { retrofit.create(NotificationApi::class.java) }
    val utilisateurApi: UtilisateurApi by lazy { retrofit.create(UtilisateurApi::class.java) }
    val mouvementApi: MouvementApi by lazy { retrofit.create(MouvementApi::class.java) }
}