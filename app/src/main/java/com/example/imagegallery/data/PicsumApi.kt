package com.example.imagegallery.data

import retrofit2.http.GET
import retrofit2.http.Path

interface DogApi {
    @GET("breeds/image/random/{count}")
    suspend fun getImages(
        @Path("count") count: Int = 20
    ): DogResponse
}