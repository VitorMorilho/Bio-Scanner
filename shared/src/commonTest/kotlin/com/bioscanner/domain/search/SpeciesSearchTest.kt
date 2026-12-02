package com.bioscanner.domain.search

import com.bioscanner.domain.model.ColorPattern
import com.bioscanner.domain.model.Dentition
import com.bioscanner.domain.model.RiskLevel
import com.bioscanner.domain.model.Species
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.Test

class SpeciesSearchTest {

    private val jararacucu = Species(
        id = "bothrops_jararacussu",
        scientificName = "Bothrops jararacussu",
        popularName = "Jararacuçu",
        family = "Viperidae",
        category = "snake",
        venomous = true,
        riskLevel = RiskLevel.HIGH,
        description = null,
        geographicDistribution = null,
        firstAidProcedure = null,
        referenceImagePath = null,
        otherNames = listOf("Surucucu-tapete"),
        colorPatterns = setOf(ColorPattern.VARIEGATED),
        dentition = "solenóglifa",
    )

    @Test
    fun `blank query matches everything`() {
        assertTrue(jararacucu.matches("  "))
    }

    @Test
    fun `ignores accents and case`() {
        assertTrue(jararacucu.matches("JARARACUCU"))
        assertTrue(jararacucu.matches("jararacuçu"))
    }

    @Test
    fun `matches scientific name family and alternative names`() {
        assertTrue(jararacucu.matches("bothrops"))
        assertTrue(jararacucu.matches("viperidae"))
        assertTrue(jararacucu.matches("tapete"))
    }

    @Test
    fun `does not match unrelated text`() {
        assertFalse(jararacucu.matches("cascavel"))
    }

    @Test
    fun `no selected pattern matches everything`() {
        assertTrue(jararacucu.hasAnyPattern(emptySet()))
        assertTrue(jararacucu.copy(colorPatterns = emptySet()).hasAnyPattern(emptySet()))
    }

    @Test
    fun `matches when the species has any of the selected patterns`() {
        assertTrue(jararacucu.hasAnyPattern(setOf(ColorPattern.VARIEGATED)))
        assertTrue(jararacucu.hasAnyPattern(setOf(ColorPattern.GREEN, ColorPattern.VARIEGATED)))
        assertFalse(jararacucu.hasAnyPattern(setOf(ColorPattern.GREEN, ColorPattern.LINED)))
    }

    @Test
    fun `species without patterns only show with no filter`() {
        assertFalse(jararacucu.copy(colorPatterns = emptySet()).hasAnyPattern(setOf(ColorPattern.UNIFORM)))
    }

    @Test
    fun `dentition is read from the seed text, ignoring case`() {
        assertEquals(Dentition.SOLENOGLYPHOUS, Dentition.fromValue("Solenóglifa"))
        assertEquals(Dentition.AGLYPHOUS, Dentition.fromValue(" áglifa "))
        assertNull(Dentition.fromValue(null))
        assertNull(Dentition.fromValue("sem presas"))
    }

    @Test
    fun `dentition filter matches any of the selected types`() {
        assertTrue(jararacucu.hasAnyDentition(emptySet()))
        assertTrue(jararacucu.hasAnyDentition(setOf(Dentition.SOLENOGLYPHOUS)))
        assertTrue(jararacucu.hasAnyDentition(setOf(Dentition.PROTEROGLYPHOUS, Dentition.SOLENOGLYPHOUS)))
        assertFalse(jararacucu.hasAnyDentition(setOf(Dentition.AGLYPHOUS, Dentition.OPISTHOGLYPHOUS)))
    }

    @Test
    fun `species without dentition only show with no filter`() {
        val unknown = jararacucu.copy(dentition = null)
        assertTrue(unknown.hasAnyDentition(emptySet()))
        assertFalse(unknown.hasAnyDentition(setOf(Dentition.AGLYPHOUS)))
    }
}
