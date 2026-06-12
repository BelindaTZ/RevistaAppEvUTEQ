package com.example.revistaappevuteq

import android.content.Context
import android.graphics.Bitmap
import android.util.LruCache
import com.android.volley.RequestQueue
import com.android.volley.toolbox.ImageLoader
import com.android.volley.toolbox.Volley

object VolleySingleton {

    @Volatile private var requestQueue: RequestQueue? = null
    @Volatile private var imageLoader: ImageLoader? = null

    fun getRequestQueue(context: Context): RequestQueue =
        requestQueue ?: synchronized(this) {
            requestQueue ?: Volley.newRequestQueue(context.applicationContext)
                .also { requestQueue = it }
        }

    fun getImageLoader(context: Context): ImageLoader =
        imageLoader ?: synchronized(this) {
            imageLoader ?: ImageLoader(
                getRequestQueue(context),
                object : ImageLoader.ImageCache {
                    private val cache = object : LruCache<String, Bitmap>(
                        (Runtime.getRuntime().maxMemory() / 1024 / 8).toInt()
                    ) {
                        override fun sizeOf(key: String, value: Bitmap) =
                            value.byteCount / 1024
                    }
                    override fun getBitmap(url: String): Bitmap? = cache[url]
                    override fun putBitmap(url: String, bitmap: Bitmap) { cache.put(url, bitmap) }
                }
            ).also { imageLoader = it }
        }
}
