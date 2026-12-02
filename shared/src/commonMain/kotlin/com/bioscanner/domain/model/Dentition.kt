package com.bioscanner.domain.model

/**
 * Tipo de dentição da serpente, usado no filtro do Glossário. Classificação
 * do CIATox/SC: áglifa (sem presa de veneno), opistóglifa (presas sulcadas no
 * fundo da boca), proteróglifa (presas pequenas e fixas na frente — corais
 * verdadeiras) e solenóglifa (presas longas e móveis na frente — jararacas e
 * cascavéis).
 *
 * No banco e no seed a dentição fica como texto em português ("solenóglifa"),
 * o mesmo valor da coluna "denticao" de tools/data/especies.csv.
 */
enum class Dentition(val value: String, val label: String) {
    AGLYPHOUS("áglifa", "Áglifa"),
    OPISTHOGLYPHOUS("opistóglifa", "Opistóglifa"),
    PROTEROGLYPHOUS("proteróglifa", "Proteróglifa"),
    SOLENOGLYPHOUS("solenóglifa", "Solenóglifa"),
    ;

    companion object {
        fun fromValue(value: String?): Dentition? =
            entries.find { it.value.equals(value?.trim(), ignoreCase = true) }
    }
}
