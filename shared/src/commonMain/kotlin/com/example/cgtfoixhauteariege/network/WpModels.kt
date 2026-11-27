package com.example.cgtfoixhauteariege.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WpRenderedTextDto(
    val rendered: String = ""
)

@Serializable
data class WpCategoryDto(
    val id: Int,
    val name: String = "",
    val slug: String = "",
    val count: Int = 0
)

@Serializable
data class WpFeaturedMediaDto(
    val id: Int = 0,
    @SerialName("source_url") val sourceUrl: String = "",
    @SerialName("alt_text") val altText: String = ""
)

@Serializable
data class WpTermDto(
    val id: Int = 0,
    val name: String = "",
    val slug: String = "",
    val taxonomy: String = ""
)

@Serializable
data class WpEmbeddedDto(
    @SerialName("wp:featuredmedia") val featuredMedia: List<WpFeaturedMediaDto> = emptyList(),
    @SerialName("wp:term") val terms: List<List<WpTermDto>> = emptyList()
)

@Serializable
data class WpPostDto(
    val id: Int,
    val date: String = "",
    val slug: String = "",
    val link: String = "",
    val title: WpRenderedTextDto = WpRenderedTextDto(),
    val excerpt: WpRenderedTextDto = WpRenderedTextDto(),
    val content: WpRenderedTextDto = WpRenderedTextDto(),
    val categories: List<Int> = emptyList(),
    @SerialName("_embedded") val embedded: WpEmbeddedDto? = null
)
