package com.example.aplicacaocountriesapi.data.remote

import com.example.aplicacaocountriesapi.data.model.Country
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Interface Retrofit para a REST Countries API v3.1.
 * Base URL configurada em RetrofitInstance: https://restcountries.com/v3.1/
 */
interface CountriesApiService {

    /**
     * Retorna todos os países disponíveis na API.
     *
     * Usamos o parâmetro [fields] para solicitar ao servidor apenas os campos
     * que nosso modelo utiliza, reduzindo significativamente o tamanho da resposta
     * (a resposta completa do /all tem ~1.5 MB; com fields cai para ~150 KB).
     *
     * GET https://restcountries.com/v3.1/all?fields=name,flags,capital,continents,population,area,currencies,languages,cca3
     */
    @GET("all")
    suspend fun getAllCountries(
        @Query("fields") fields: String =
            "name,flags,capital,continents,population,area,currencies,languages,cca3"
    ): List<Country>
}
