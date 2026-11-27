package com.example.cgtfoixhauteariege.network

import com.example.cgtfoixhauteariege.createPlatformHttpClient
import com.example.cgtfoixhauteariege.isDebugBuild
import io.ktor.client.HttpClient

object CgtHttpClientProvider {
    val client: HttpClient by lazy {
        createPlatformHttpClient(ApiConfig.CgtJson, isDebugBuild())
    }
}
