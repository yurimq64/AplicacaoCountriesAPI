package com.example.aplicacaocountriesapi.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplicacaocountriesapi.data.model.Country
import com.example.aplicacaocountriesapi.data.repository.CountriesRepository
import com.example.aplicacaocountriesapi.data.repository.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ---------------------------------------------------------------------------
// Enum de Continentes
// ---------------------------------------------------------------------------

/**
 * Representa os continentes disponíveis como filtro.
 *
 * [displayName] é o rótulo exibido na UI (chips/botões).
 * [apiValue]    é o valor exato retornado pela API no campo "continents",
 *               usado na comparação durante o filtro local.
 */
enum class Continent(val displayName: String, val apiValue: String) {
    ALL("Todos", ""),
    AFRICA("África", "Africa"),
    AMERICAS("Américas", "Americas"),
    ASIA("Ásia", "Asia"),
    EUROPE("Europa", "Europe"),
    OCEANIA("Oceania", "Oceania"),
    ANTARCTIC("Antártica", "Antarctic")
}

// ---------------------------------------------------------------------------
// Estado de UI
// ---------------------------------------------------------------------------

/**
 * Representa todos os dados que a UI precisa para se renderizar.
 *
 * Usar uma única data class de estado (UI State Holder) é a prática recomendada
 * pelo Google — evita estados inconsistentes que surgem ao usar múltiplos StateFlows.
 *
 * @param isLoading         true enquanto a requisição está em andamento
 * @param countries         lista de países a ser exibida (já filtrada)
 * @param errorMessage      mensagem de erro, ou null se não houver erro
 * @param selectedContinent continente ativo no filtro
 */
data class CountriesUiState(
    val isLoading: Boolean = false,
    val countries: List<Country> = emptyList(),
    val errorMessage: String? = null,
    val selectedContinent: Continent = Continent.ALL
)

// ---------------------------------------------------------------------------
// ViewModel
// ---------------------------------------------------------------------------

/**
 * ViewModel responsável por:
 * 1. Buscar os países via [CountriesRepository] ao ser criado
 * 2. Manter a lista completa em memória para filtragem local instantânea
 * 3. Expor [uiState] como StateFlow imutável para a UI observar
 * 4. Aplicar filtros por continente sem novas chamadas de rede
 */
class CountriesViewModel(
    private val repository: CountriesRepository = CountriesRepository()
) : ViewModel() {

    /**
     * Lista completa de países carregada da API — nunca alterada após a carga inicial.
     * O filtro opera sobre ela e grava o resultado em [_uiState].
     */
    private var allCountries: List<Country> = emptyList()

    /**
     * Estado mutável interno — só o ViewModel pode escrever nele.
     */
    private val _uiState = MutableStateFlow(CountriesUiState())

    /**
     * Estado público imutável exposto à UI.
     * A UI só pode ler; nunca pode alterar o estado diretamente.
     */
    val uiState: StateFlow<CountriesUiState> = _uiState.asStateFlow()

    // Inicia a busca dos países assim que o ViewModel é criado
    init {
        fetchCountries()
    }

    // ---------------------------------------------------------------------------
    // Busca na API
    // ---------------------------------------------------------------------------

    /**
     * Faz a requisição ao repositório e atualiza o estado de UI.
     *
     * Usa [viewModelScope] para garantir que a coroutine seja cancelada
     * automaticamente quando o ViewModel for destruído, evitando memory leaks.
     */
    fun fetchCountries() {
        viewModelScope.launch {
            // 1. Sinaliza carregamento e limpa qualquer erro anterior
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            // 2. Delega a busca ao repositório
            when (val result = repository.getAllCountries()) {

                is Result.Success -> {
                    allCountries = result.data
                    // Aplica o filtro do continente atualmente selecionado
                    val filtered = applyFilter(allCountries, _uiState.value.selectedContinent)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            countries = filtered,
                            errorMessage = null
                        )
                    }
                }

                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }

                // Loading é gerenciado localmente acima; não é emitido pelo repositório
                is Result.Loading -> Unit
            }
        }
    }

    // ---------------------------------------------------------------------------
    // Filtro por Continente
    // ---------------------------------------------------------------------------

    /**
     * Atualiza o continente selecionado e re-aplica o filtro sobre a lista em memória.
     *
     * Não faz nenhuma nova chamada de rede — a filtragem é inteiramente local.
     *
     * @param continent continente selecionado pelo usuário
     */
    fun onContinentSelected(continent: Continent) {
        val filtered = applyFilter(allCountries, continent)
        _uiState.update {
            it.copy(
                selectedContinent = continent,
                countries = filtered
            )
        }
    }

    /**
     * Retorna a sublista de países do [continent] selecionado.
     *
     * Se [Continent.ALL] for selecionado, a lista completa é retornada sem filtro.
     * A comparação usa [apiValue] que corresponde exatamente ao valor retornado pela API.
     *
     * @param source    lista completa de países (imutável)
     * @param continent continente a ser aplicado como filtro
     * @return lista filtrada, já ordenada (a ordenação é preservada da carga inicial)
     */
    private fun applyFilter(source: List<Country>, continent: Continent): List<Country> {
        return if (continent == Continent.ALL) {
            source
        } else {
            source.filter { country ->
                country.continents.any { it.equals(continent.apiValue, ignoreCase = true) }
            }
        }
    }
}
