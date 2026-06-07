package com.example.elearningapp.data.video

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import java.io.File

@OptIn(UnstableApi::class)
object VideoCacheManager {
    private const val CACHE_DIR_NAME = "exoplayer_video_cache"
    private const val MAX_CACHE_SIZE = 100 * 1024 * 1024L // 100 MB

    private var simpleCache: SimpleCache? = null
    private var databaseProvider: StandaloneDatabaseProvider? = null

    @JvmStatic
    @Synchronized
    fun getCache(context: Context): SimpleCache {
        val dbProvider = databaseProvider ?: StandaloneDatabaseProvider(context).also { databaseProvider = it }

        return simpleCache ?: SimpleCache(
            File(context.cacheDir, CACHE_DIR_NAME),
            LeastRecentlyUsedCacheEvictor(MAX_CACHE_SIZE),
            dbProvider
        ).also { simpleCache = it }
    }

    @JvmStatic
    fun getCacheDataSourceFactory(context: Context): CacheDataSource.Factory {
        val cache = getCache(context)
        val upstreamFactory = DefaultHttpDataSource.Factory()

        return CacheDataSource.Factory()
            .setCache(cache)
            .setUpstreamDataSourceFactory(upstreamFactory)
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
    }

    @JvmStatic
    fun clearCache() {
        simpleCache?.let { cache ->
            try {
                for (key in cache.keys) {
                    cache.removeResource(key)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
