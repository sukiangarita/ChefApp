package com.example.chefapp.network

import com.example.chefapp.model.MealsResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface ReccetasService {
    @GET("search.php")
    suspend fun getMeals(@Query("s") query: String): MealsResponse
}