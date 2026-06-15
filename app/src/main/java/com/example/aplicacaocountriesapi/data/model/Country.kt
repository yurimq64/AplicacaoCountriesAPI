package com.example.aplicacaocountriesapi.data.model

import com.google.gson.annotations.SerializedName

/**
 * Representa um país retornado pela REST Countries API v3.1.
 * Mapeamos apenas os campos necessários para a UI.
 */
data class Country(
    @SerializedName("name")
    val name: Name,

    @SerializedName("flags")
    val flags: Flags,

    @SerializedName("capital")
    val capital: List<String>?,

    @SerializedName("continents")
    val continents: List<String>,

    @SerializedName("population")
    val population: Long,

    @SerializedName("area")
    val area: Double?,

    @SerializedName("currencies")
    val currencies: Map<String, Currency>?,

    @SerializedName("languages")
    val languages: Map<String, String>?,

    @SerializedName("cca3")
    val cca3: String  // Código ISO 3166-1 alpha-3 — usado como ID de navegação
)

/**
 * Nome do país.
 * [common] → nome curto exibido na lista (ex.: "Brazil")
 * [official] → nome formal exibido no detalhe (ex.: "Federative Republic of Brazil")
 */
data class Name(
    @SerializedName("common")
    val common: String,

    @SerializedName("official")
    val official: String
)

/**
 * URLs da bandeira do país.
 * Preferimos [png] para exibição com Coil; [svg] fica disponível como fallback.
 */
data class Flags(
    @SerializedName("png")
    val png: String,

    @SerializedName("svg")
    val svg: String,

    @SerializedName("alt")
    val alt: String?  // Descrição acessível da bandeira (pode ser nula)
)

/**
 * Moeda de um país.
 * A API retorna um Map<CódigoISO, Currency>, ex.: {"BRL": {"name": "Brazilian real", "symbol": "R$"}}
 */
data class Currency(
    @SerializedName("name")
    val name: String,

    @SerializedName("symbol")
    val symbol: String?
)
