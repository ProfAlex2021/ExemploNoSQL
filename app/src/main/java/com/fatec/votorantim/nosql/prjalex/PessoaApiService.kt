package com.fatec.votorantim.nosql.prjalex

import retrofit2.Call
import retrofit2.http.GET

interface PessoaApi {

    @GET("Pessoa/.json")
    fun listarPessoa(): Call<Map<String, Pessoa>>
}

