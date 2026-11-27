package com.example.cgtfoixhauteariege.network

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.example.cgtfoixhauteariege.decodeImageBitmap
import io.ktor.client.request.get
import io.ktor.client.statement.readRawBytes
import io.ktor.http.isSuccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object RemoteImageCache {
    private const val MAX_ENTRIES = 30
    private val cache = mutableMapOf<String, ImageBitmap>()
    private val insertionOrder = ArrayDeque<String>()

    fun get(url: String): ImageBitmap? = cache[url]

    fun put(url: String, bitmap: ImageBitmap) {
        if (cache.containsKey(url)) return
        if (cache.size >= MAX_ENTRIES) {
            val oldest = insertionOrder.removeFirstOrNull()
            if (oldest != null) {
                cache.remove(oldest)
            }
        }
        cache[url] = bitmap
        insertionOrder.addLast(url)
    }
}

@Composable
fun RemoteCoverImage(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    fallback: @Composable () -> Unit
) {
    val cleanUrl = url?.trim().orEmpty()
    var bitmap by remember(cleanUrl) {
        mutableStateOf(if (cleanUrl.isNotEmpty()) RemoteImageCache.get(cleanUrl) else null)
    }

    LaunchedEffect(cleanUrl) {
        if (cleanUrl.isNotEmpty() && bitmap == null) {
            val loaded = withContext(Dispatchers.Default) {
                runCatching {
                    val response = CgtHttpClientProvider.client.get(cleanUrl)
                    if (!response.status.isSuccess()) return@runCatching null
                    val bytes = response.readRawBytes()
                    decodeImageBitmap(bytes)
                }.getOrNull()
            }
            if (loaded != null) {
                RemoteImageCache.put(cleanUrl, loaded)
                bitmap = loaded
            }
        }
    }

    Box(modifier = modifier) {
        val currentBitmap = bitmap
        if (currentBitmap != null) {
            Image(
                bitmap = currentBitmap,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            fallback()
        }
    }
}
