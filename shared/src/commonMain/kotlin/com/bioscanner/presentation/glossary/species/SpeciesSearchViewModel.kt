package com.bioscanner.presentation.glossary.species

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bioscanner.domain.model.ColorPattern
import com.bioscanner.domain.model.Dentition
import com.bioscanner.domain.model.Species
import com.bioscanner.domain.repository.SpeciesRepository
import com.bioscanner.domain.search.hasAnyDentition
import com.bioscanner.domain.search.hasAnyPattern
import com.bioscanner.domain.search.matches
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

private const val KEY_QUERY = "query"

// Guardado como texto ("GREEN,LINED"): String é salvável em qualquer plataforma.
private const val KEY_PATTERNS = "patterns"
private const val KEY_DENTITIONS = "dentitions"

data class SpeciesSearchUiState(
    val loading: Boolean = true,
    val query: String = "",
    val selectedPatterns: Set<ColorPattern> = emptySet(),
    val selectedDentitions: Set<Dentition> = emptySet(),
    val results: List<Species> = emptyList(),
    val total: Int = 0,
)

class SpeciesSearchViewModel(
    repository: SpeciesRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val uiState: StateFlow<SpeciesSearchUiState> = combine(
        repository.observeAllSpecies(),
        savedStateHandle.getStateFlow(KEY_QUERY, ""),
        savedStateHandle.getStateFlow(KEY_PATTERNS, ""),
        savedStateHandle.getStateFlow(KEY_DENTITIONS, ""),
    ) { all, query, patternNames, dentitionNames ->
        val patterns = patternNames.toEnumSet<ColorPattern>()
        val dentitions = dentitionNames.toEnumSet<Dentition>()
        SpeciesSearchUiState(
            loading = false,
            query = query,
            selectedPatterns = patterns,
            selectedDentitions = dentitions,
            results = all.filter {
                it.matches(query) && it.hasAnyPattern(patterns) && it.hasAnyDentition(dentitions)
            },
            total = all.size,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SpeciesSearchUiState())

    fun onQueryChange(query: String) {
        savedStateHandle[KEY_QUERY] = query
    }

    fun onPatternToggle(pattern: ColorPattern) = toggle(KEY_PATTERNS, pattern)

    fun onDentitionToggle(dentition: Dentition) = toggle(KEY_DENTITIONS, dentition)

    private inline fun <reified E : Enum<E>> toggle(key: String, value: E) {
        val current = savedStateHandle.get<String>(key).orEmpty().toEnumSet<E>()
        val updated = if (value in current) current - value else current + value
        savedStateHandle[key] = updated.joinToString(",") { it.name }
    }
}

private inline fun <reified E : Enum<E>> String.toEnumSet(): Set<E> =
    split(",").mapNotNull { name -> enumValues<E>().find { it.name == name } }.toSet()
