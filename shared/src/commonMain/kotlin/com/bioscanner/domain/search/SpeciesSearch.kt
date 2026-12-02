package com.bioscanner.domain.search

import com.bioscanner.domain.model.ColorPattern
import com.bioscanner.domain.model.Dentition
import com.bioscanner.domain.model.Species

/**
 * Busca sem acento e sem maiúsculas em nome popular, científico, nomes
 * alternativos e família — "jararaca" acha "Jararacuçu", "boipeva" acha
 * Xenodon merremii pelo nome alternativo.
 */
fun Species.matches(query: String): Boolean {
    val q = query.normalizedForSearch()
    if (q.isEmpty()) return true
    return (listOfNotNull(popularName, scientificName, family) + otherNames)
        .any { it.normalizedForSearch().contains(q) }
}

/**
 * Filtro de padrão de cor: nenhum marcado = todas; vários marcados = basta ter
 * um deles (marcar "Verde" e "Lineado" mostra as verdes e as lineadas).
 */
fun Species.hasAnyPattern(selected: Set<ColorPattern>): Boolean =
    selected.isEmpty() || colorPatterns.any { it in selected }

/**
 * Filtro de dentição, com a mesma regra do de cor: nenhum marcado = todas;
 * vários = qualquer um deles. Espécie sem dentição conhecida só aparece sem filtro.
 */
fun Species.hasAnyDentition(selected: Set<Dentition>): Boolean =
    selected.isEmpty() || Dentition.fromValue(dentition) in selected

// Sem java.text.Normalizer no iOS: tabela dos acentos usados em português
// (os nomes vêm do GBIF/CSV em pt-BR e latim, que não tem acento).
private val ACCENTS = mapOf(
    'á' to 'a', 'à' to 'a', 'â' to 'a', 'ã' to 'a', 'ä' to 'a',
    'é' to 'e', 'è' to 'e', 'ê' to 'e', 'ë' to 'e',
    'í' to 'i', 'ì' to 'i', 'î' to 'i', 'ï' to 'i',
    'ó' to 'o', 'ò' to 'o', 'ô' to 'o', 'õ' to 'o', 'ö' to 'o',
    'ú' to 'u', 'ù' to 'u', 'û' to 'u', 'ü' to 'u',
    'ç' to 'c', 'ñ' to 'n',
)

internal fun String.normalizedForSearch(): String =
    trim().lowercase().map { ACCENTS[it] ?: it }.joinToString("")
