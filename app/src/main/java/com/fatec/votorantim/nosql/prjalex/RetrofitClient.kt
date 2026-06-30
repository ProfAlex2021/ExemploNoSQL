package com.fatec.votorantim.nosql.prjalex

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val BASE_URL =
        "https://exemplo-nosql-default-rtdb.firebaseio.com/"

    val api: PessoaApi by lazy {

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PessoaApi::class.java)
    }
}

