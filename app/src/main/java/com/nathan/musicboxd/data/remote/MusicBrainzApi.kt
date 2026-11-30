package com.nathan.musicboxd.data.remote

import android.os.SystemClock
import com.nathan.musicboxd.data.remote.dto.ReleaseDto
import com.nathan.musicboxd.data.remote.dto.ReleaseListResponse
import com.nathan.musicboxd.data.remote.dto.ReleaseGroupSearchResponse
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface MusicBrainzApi {

    @GET("ws/2/release-group")
    suspend fun searchReleaseGroups(
        @Query("query") query: String,
        @Query("limit") limit: Int = 25,
        @Query("fmt") format: String = "json"
    ): ReleaseGroupSearchResponse

    @GET("ws/2/release")
    suspend fun getReleasesForGroup(
        @Query("release-group") releaseGroupId: String,
        @Query("limit") limit: Int = 1,
        @Query("fmt") format: String = "json"
    ): ReleaseListResponse

    @GET("ws/2/release/{id}")
    suspend fun getRelease(
        @Path("id") id: String,
        @Query("inc") include: String = "recordings+artist-credits",
        @Query("fmt") format: String = "json"
    ): ReleaseDto

    companion object {
        private const val BASE_URL = "https://musicbrainz.org/"
        private const val MIN_INTERVAL_MS = 1100L

        private val rateLock = Any()
        private var lastRequestAt = 0L

        fun create(): MusicBrainzApi {
            val client = OkHttpClient.Builder()
                .addInterceptor { chain ->
                    val waitMs = synchronized(rateLock) {
                        val now = SystemClock.elapsedRealtime()
                        val elapsed = now - lastRequestAt
                        val wait = if (lastRequestAt == 0L || elapsed >= MIN_INTERVAL_MS) 0L else (MIN_INTERVAL_MS - elapsed)
                        lastRequestAt = now + wait
                        wait
                    }
                    if (waitMs > 0) {
                        Thread.sleep(waitMs)
                    }
                    val request = chain.request().newBuilder()
                        .header("User-Agent", "Musicboxd/1.0 (nathanmorgan0912@gmail.com)")
                        .build()
                    chain.proceed(request)
                }
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(MusicBrainzApi::class.java)
        }
    }
}