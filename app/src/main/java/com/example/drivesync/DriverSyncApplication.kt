package com.example.drivesync

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import dagger.hilt.android.HiltAndroidApp
import okhttp3.OkHttpClient

@HiltAndroidApp
class DriverSyncApplication : Application(), ImageLoaderFactory {


//     App-wide Coil loader. Some image hosts (e.g. Wikimedia) reject OkHttp's default
//     User-Agent with 403, so every image request identifies the app explicitly.

    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .okHttpClient {
                OkHttpClient.Builder()
                    .addInterceptor { chain ->
                        chain.proceed(
                            chain.request().newBuilder()
                                .header("User-Agent", USER_AGENT)
                                .build()
                        )
                    }
                    .build()
            }
            .crossfade(true)
            .build()

    private companion object {
        const val USER_AGENT = "DriveSync/1.0 (Android; vehicle dashboard demo)"
    }
}
