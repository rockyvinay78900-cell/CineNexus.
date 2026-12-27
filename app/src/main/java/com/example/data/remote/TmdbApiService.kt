package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

data class TmdbPagedResponse<T>(
    val page: Int = 1,
    val results: List<T> = emptyList(),
    @Json(name = "total_pages") val totalPages: Int = 1,
    @Json(name = "total_results") val totalResults: Int = 0
)

data class TmdbMovieDto(
    val id: Int,
    val title: String? = null,
    val name: String? = null,
    val overview: String? = null,
    @Json(name = "poster_path") val posterPath: String? = null,
    @Json(name = "backdrop_path") val backdropPath: String? = null,
    @Json(name = "release_date") val releaseDate: String? = null,
    @Json(name = "first_air_date") val firstAirDate: String? = null,
    @Json(name = "original_language") val originalLanguage: String? = null,
    @Json(name = "genre_ids") val genreIds: List<Int>? = null,
    @Json(name = "vote_average") val voteAverage: Double? = null,
    @Json(name = "vote_count") val voteCount: Int? = null,
    @Json(name = "media_type") val mediaType: String? = null,
    @Json(name = "profile_path") val profilePath: String? = null,
    @Json(name = "known_for_department") val knownForDepartment: String? = null
)

data class TmdbGenreDto(
    val id: Int,
    val name: String
)

data class TmdbStudioDto(
    val id: Int? = null,
    val name: String = "",
    @Json(name = "origin_country") val originCountry: String? = null
)

data class TmdbCountryDto(
    @Json(name = "iso_3166_1") val code: String? = null,
    val name: String = ""
)

data class TmdbCastDto(
    val id: Int,
    val name: String = "",
    val character: String? = null,
    @Json(name = "profile_path") val profilePath: String? = null
)

data class TmdbCrewDto(
    val id: Int,
    val name: String = "",
    val job: String? = null,
    val department: String? = null,
    @Json(name = "profile_path") val profilePath: String? = null
)

data class TmdbCreditsDto(
    val cast: List<TmdbCastDto> = emptyList(),
    val crew: List<TmdbCrewDto> = emptyList()
)

data class TmdbImageDto(
    @Json(name = "file_path") val filePath: String = ""
)

data class TmdbImagesDto(
    val backdrops: List<TmdbImageDto> = emptyList(),
    val posters: List<TmdbImageDto> = emptyList(),
    val profiles: List<TmdbImageDto> = emptyList()
)

data class TmdbVideoDto(
    val id: String = "",
    val name: String = "",
    val site: String = "",
    val key: String = "",
    val type: String = ""
)

data class TmdbVideosDto(
    val results: List<TmdbVideoDto> = emptyList()
)

data class TmdbReviewAuthorDetailsDto(
    val rating: Double? = null
)

data class TmdbReviewDto(
    val id: String = "",
    val author: String = "",
    val content: String = "",
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "author_details") val authorDetails: TmdbReviewAuthorDetailsDto? = null
)

data class TmdbReviewsDto(
    val results: List<TmdbReviewDto> = emptyList()
)

data class TmdbWatchProviderDto(
    @Json(name = "provider_id") val providerId: Int = 0,
    @Json(name = "provider_name") val providerName: String = "",
    @Json(name = "logo_path") val logoPath: String? = null
)

data class TmdbRegionProvidersDto(
    val link: String? = null,
    val flatrate: List<TmdbWatchProviderDto>? = null,
    val rent: List<TmdbWatchProviderDto>? = null,
    val buy: List<TmdbWatchProviderDto>? = null
)

data class TmdbWatchProvidersResponseDto(
    val results: Map<String, TmdbRegionProvidersDto> = emptyMap()
)

data class TmdbMovieDetailDto(
    val id: Int,
    val title: String = "",
    val tagline: String? = null,
    val overview: String? = null,
    @Json(name = "release_date") val releaseDate: String? = null,
    val runtime: Int? = null,
    @Json(name = "original_language") val originalLanguage: String? = null,
    val genres: List<TmdbGenreDto> = emptyList(),
    val budget: Long? = null,
    val revenue: Long? = null,
    val status: String? = null,
    @Json(name = "poster_path") val posterPath: String? = null,
    @Json(name = "backdrop_path") val backdropPath: String? = null,
    @Json(name = "vote_average") val voteAverage: Double? = null,
    @Json(name = "vote_count") val voteCount: Int? = null,
    @Json(name = "production_companies") val productionCompanies: List<TmdbStudioDto> = emptyList(),
    @Json(name = "production_countries") val productionCountries: List<TmdbCountryDto> = emptyList(),
    val credits: TmdbCreditsDto? = null,
    val images: TmdbImagesDto? = null,
    val videos: TmdbVideosDto? = null,
    val reviews: TmdbReviewsDto? = null,
    @Json(name = "watch/providers") val watchProviders: TmdbWatchProvidersResponseDto? = null
)

data class TmdbPersonCreditDto(
    val id: Int,
    val title: String? = null,
    val name: String? = null,
    val character: String? = null,
    val job: String? = null,
    val department: String? = null,
    @Json(name = "media_type") val mediaType: String? = null,
    @Json(name = "poster_path") val posterPath: String? = null,
    @Json(name = "release_date") val releaseDate: String? = null,
    @Json(name = "vote_average") val voteAverage: Double? = null
)

data class TmdbCombinedCreditsDto(
    val cast: List<TmdbPersonCreditDto> = emptyList(),
    val crew: List<TmdbPersonCreditDto> = emptyList()
)

data class TmdbPersonDetailDto(
    val id: Int,
    val name: String = "",
    val biography: String? = null,
    val birthday: String? = null,
    @Json(name = "place_of_birth") val placeOfBirth: String? = null,
    @Json(name = "known_for_department") val knownForDepartment: String? = null,
    @Json(name = "profile_path") val profilePath: String? = null,
    @Json(name = "combined_credits") val combinedCredits: TmdbCombinedCreditsDto? = null,
    val images: TmdbImagesDto? = null
)

interface TmdbApiService {
    @GET("trending/movie/week")
    suspend fun getTrendingMovies(
        @Query("page") page: Int = 1,
        @Query("api_key") apiKey: String? = null
    ): TmdbPagedResponse<TmdbMovieDto>

    @GET("movie/now_playing")
    suspend fun getNowPlaying(
        @Query("page") page: Int = 1,
        @Query("api_key") apiKey: String? = null
    ): TmdbPagedResponse<TmdbMovieDto>

    @GET("movie/upcoming")
    suspend fun getUpcoming(
        @Query("page") page: Int = 1,
        @Query("api_key") apiKey: String? = null
    ): TmdbPagedResponse<TmdbMovieDto>

    @GET("discover/movie")
    suspend fun discoverMovies(
        @Query("with_original_language") languageCode: String,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("page") page: Int = 1,
        @Query("api_key") apiKey: String? = null
    ): TmdbPagedResponse<TmdbMovieDto>

    @GET("search/multi")
    suspend fun searchMulti(
        @Query("query") query: String,
        @Query("page") page: Int = 1,
        @Query("api_key") apiKey: String? = null
    ): TmdbPagedResponse<TmdbMovieDto>

    @GET("search/movie")
    suspend fun searchMovie(
        @Query("query") query: String,
        @Query("year") year: Int? = null,
        @Query("api_key") apiKey: String? = null
    ): TmdbPagedResponse<TmdbMovieDto>

    @GET("search/person")
    suspend fun searchPerson(
        @Query("query") query: String,
        @Query("api_key") apiKey: String? = null
    ): TmdbPagedResponse<TmdbMovieDto>

    @GET("movie/{movie_id}")
    suspend fun getMovieDetail(
        @Path("movie_id") movieId: Int,
        @Query("append_to_response") append: String = "credits,images,reviews,videos,watch/providers",
        @Query("api_key") apiKey: String? = null
    ): TmdbMovieDetailDto

    @GET("person/{person_id}")
    suspend fun getPersonDetail(
        @Path("person_id") personId: Int,
        @Query("append_to_response") append: String = "combined_credits,images",
        @Query("api_key") apiKey: String? = null
    ): TmdbPersonDetailDto

    companion object {
        const val BASE_URL = "https://api.themoviedb.org/3/"
        const val IMAGE_W500 = "https://image.tmdb.org/t/p/w500"
        const val IMAGE_W780 = "https://image.tmdb.org/t/p/w780"
        const val IMAGE_W342 = "https://image.tmdb.org/t/p/w342"

        fun create(readToken: String?): TmdbApiService {
            val client = OkHttpClient.Builder()
                .connectTimeout(12, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .addInterceptor { chain ->
                    val reqBuilder = chain.request().newBuilder()
                        .header("Accept", "application/json")
                    if (!readToken.isNullOrBlank()) {
                        reqBuilder.header("Authorization", "Bearer $readToken")
                    }
                    chain.proceed(reqBuilder.build())
                }
                .build()

            val moshi = Moshi.Builder()
                .add(KotlinJsonAdapterFactory())
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(TmdbApiService::class.java)
        }
    }
}
