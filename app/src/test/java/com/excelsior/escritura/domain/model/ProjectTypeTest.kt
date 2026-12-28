package com.excelsior.escritura.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProjectTypeTest {
    @Test
    fun fictionProjectsReceiveAllBaseAreasInOrder() {
        val expected = listOf(
            "Premisa",
            "Personajes",
            "Relaciones",
            "Mundo y reglas",
            "Lugares",
            "Cronología",
            "Trama y arcos",
            "Capítulos",
            "Estilo",
            "Ideas sueltas"
        )

        assertEquals(expected, suggestedAreas(ProjectType.NOVELA))
        assertEquals(expected, suggestedAreas(ProjectType.FANFIC))
    }

    @Test
    fun everyProjectTypeHasAtLeastOneSuggestedArea() {
        ProjectType.entries.forEach { type ->
            assertTrue(suggestedAreas(type).isNotEmpty())
        }
    }

    @Test
    fun standardWorldAreasContainEveryRequestedTopicInOrder() {
        assertEquals(
            listOf(
                "Personajes",
                "Glosario del mundo",
                "Lugares del mundo",
                "Grupos y facciones del mundo",
                "Poderes y leyes de estos",
                "Reglas y leyes de los reinos",
                "Eventos dentro de la historia",
                "Especies del planeta",
                "Objetos importantes",
                "Documentos relacionados"
            ),
            standardWorldAreas
        )
    }
}
