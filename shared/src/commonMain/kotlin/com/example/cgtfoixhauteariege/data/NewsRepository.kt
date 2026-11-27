package com.example.cgtfoixhauteariege.data

import com.example.cgtfoixhauteariege.model.ArticleDto
import com.example.cgtfoixhauteariege.network.ApiConfig
import com.example.cgtfoixhauteariege.network.CgtHttpClientProvider
import com.example.cgtfoixhauteariege.network.WpCategoryDto
import com.example.cgtfoixhauteariege.network.WpPostDto
import com.example.cgtfoixhauteariege.network.decodeHtmlEntities
import com.example.cgtfoixhauteariege.network.extractFirstPdfUrl
import com.example.cgtfoixhauteariege.network.formatWpDateToFrench
import com.example.cgtfoixhauteariege.network.htmlToReadableText
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.isSuccess

data class NewsPageResult(
    val articles: List<ArticleDto>,
    val page: Int,
    val totalPages: Int,
    val totalItems: Int
)

class NewsRepository(
    private val cache: LocalCacheStore,
    private val client: HttpClient = CgtHttpClientProvider.client
) {
    fun loadCachedCategories(): List<WpCategoryDto> = cache.loadNewsCategories()

    fun loadCachedArticles(): List<ArticleDto> = cache.loadArticles()

    suspend fun fetchCategories(): Result<List<WpCategoryDto>> = runCatching {
        val response = client.get(ApiConfig.WP_CATEGORIES) {
            parameter("hide_empty", true)
            parameter("per_page", 100)
            parameter("_fields", "id,name,slug,count")
        }
        if (!response.status.isSuccess()) {
            error("HTTP ${response.status.value}")
        }
        val categories = response.body<List<WpCategoryDto>>().map { cat ->
            cat.copy(name = decodeHtmlEntities(cat.name))
        }
        cache.saveNewsCategories(categories)
        categories
    }

    suspend fun fetchPosts(
        page: Int = 1,
        perPage: Int = ApiConfig.DEFAULT_PER_PAGE,
        categoryId: Int? = null
    ): Result<NewsPageResult> = runCatching {
        val response = client.get(ApiConfig.WP_POSTS) {
            parameter("_embed", "wp:featuredmedia,wp:term")
            parameter("per_page", perPage)
            parameter("page", page)
            parameter("_fields", "id,date,slug,link,title,excerpt,content,categories,_links,_embedded")
            if (categoryId != null) {
                parameter("categories", categoryId)
            }
        }
        if (!response.status.isSuccess()) {
            error("HTTP ${response.status.value}")
        }

        val totalItems = response.headers["X-WP-Total"]?.toIntOrNull() ?: 0
        val totalPages = (response.headers["X-WP-TotalPages"]?.toIntOrNull() ?: 1).coerceAtLeast(1)
        val rawPosts = response.body<List<WpPostDto>>()
        val mapped = rawPosts.map(::mapWpPostToArticleDto)

        if (page == 1 && categoryId == null && mapped.isNotEmpty()) {
            cache.saveArticles(mapped)
        }

        NewsPageResult(
            articles = mapped,
            page = page,
            totalPages = totalPages,
            totalItems = totalItems
        )
    }

    private fun mapWpPostToArticleDto(post: WpPostDto): ArticleDto {
        val featuredImageUrl = post.embedded
            ?.featuredMedia
            ?.firstOrNull()
            ?.sourceUrl
            ?.takeIf { it.isNotBlank() }

        val firstCategoryTerm = post.embedded
            ?.terms
            ?.flatten()
            ?.firstOrNull { it.taxonomy == "category" }

        val categoryLabel = firstCategoryTerm?.name?.let(::decodeHtmlEntities) ?: "Actualités UL"
        val categorySlug = firstCategoryTerm?.slug?.ifBlank { "all" } ?: "all"
        val cleanContent = htmlToReadableText(post.content.rendered)
        val cleanExcerpt = htmlToReadableText(post.excerpt.rendered)
            .ifBlank { cleanContent.take(180) }

        return ArticleDto(
            id = post.id,
            title = decodeHtmlEntities(post.title.rendered).trim(),
            excerpt = cleanExcerpt,
            content = cleanContent.ifBlank { cleanExcerpt },
            dateIso = post.date,
            dateLabel = formatWpDateToFrench(post.date),
            sector = categorySlug,
            sectorLabel = categoryLabel,
            featuredImageUrl = featuredImageUrl,
            tractPdfUrl = extractFirstPdfUrl(post.content.rendered),
            webUrl = post.link,
            categoryIds = post.categories
        )
    }
}
