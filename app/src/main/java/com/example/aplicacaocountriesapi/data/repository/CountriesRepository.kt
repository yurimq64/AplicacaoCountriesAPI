package com.example.aplicacaocountriesapi.data.repository

import com.example.aplicacaocountriesapi.data.model.Country
import com.example.aplicacaocountriesapi.data.remote.RetrofitInstance

/**
 * Sealed class que representa os três estados possíveis de uma operação assíncrona.
 *
 * O ViewModel e a UI observam esse tipo para decidir o que exibir:
 * - [Loading]  → mostrar indicador de progresso
 * - [Success]  → exibir a lista de países
 * - [Error]    → exibir mensagem de erro com opção de retry
 */
sealed class Result<out T> {
    object Loading : Result<Nothing>()
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
}

/**
 * Repositório responsável por abstrair a origem dos dados da camada de UI.
 *
 * O ViewModel nunca se comunica diretamente com o [RetrofitInstance] ou
 * qualquer outra fonte de dados — ele sempre passa pelo repositório.
 * Isso facilita futuros testes unitários (basta mockar o repositório)
 * e permite trocar a fonte de dados (ex.: adicionar cache local com Room)
 * sem alterar nada na UI ou no ViewModel.
 */
class CountriesRepository {

    private val apiService = RetrofitInstance.api

    /**
     * Busca todos os países disponíveis na API.
     *
     * Executa em uma coroutine (suspend fun), portanto deve ser chamada
     * a partir de um CoroutineScope — tipicamente o [viewModelScope] do ViewModel.
     *
     * Fluxo:
     * 1. Emite [Result.Loading] antes da chamada (controlado pelo ViewModel)
     * 2. Em caso de sucesso → retorna [Result.Success] com a lista ordenada por nome
     * 3. Em caso de falha de rede ou parsing → retorna [Result.Error] com a mensagem
     *
     * @return [Result] encapsulando o estado da operação
     */
    suspend fun getAllCountries(): Result<List<Country>> {
        return try {
            val countries = apiService.getAllCountries()
            // Ordena alfabeticamente pelo nome comum para facilitar a leitura na lista
            val sorted = countries.sortedBy { it.name.common }
            Result.Success(sorted)
        } catch (e: retrofit2.HttpException) {
            // Erros HTTP com status code ≥ 400 (ex.: 404, 500)
            Result.Error("Erro do servidor: ${e.code()} - ${e.message()}")
        } catch (e: java.io.IOException) {
            // Falhas de rede: sem conexão, timeout, DNS etc.
            Result.Error("Sem conexão com a internet. Verifique sua rede e tente novamente.")
        } catch (e: Exception) {
            // Qualquer outro erro inesperado (ex.: falha de parsing JSON)
            Result.Error("Erro inesperado: ${e.localizedMessage ?: "Erro desconhecido"}")
        }
    }
}
