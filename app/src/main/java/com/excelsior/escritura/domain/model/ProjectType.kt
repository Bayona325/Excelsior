package com.excelsior.escritura.domain.model

enum class ProjectType(val label: String) {
    NOVELA("Novela"),
    FANFIC("Fanfic"),
    WORLDBUILDING("Worldbuilding"),
    GUION("Guion"),
    ENSAYO("Ensayo"),
    OTRO("Otro");

    companion object {
        fun fromStoredValue(value: String): ProjectType =
            entries.firstOrNull { it.name == value } ?: OTRO
    }
}

val standardWorldAreas = listOf(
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
)

fun suggestedAreas(type: ProjectType): List<String> = when (type) {
    ProjectType.NOVELA, ProjectType.FANFIC -> listOf(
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
    ProjectType.WORLDBUILDING -> listOf(
        "Mundo y reglas", "Lugares", "Personajes", "Relaciones",
        "Cronología", "Ideas sueltas"
    )
    ProjectType.GUION -> listOf(
        "Premisa", "Personajes", "Lugares", "Trama y arcos",
        "Escenas", "Diálogos", "Estilo", "Ideas sueltas"
    )
    ProjectType.ENSAYO -> listOf(
        "Tesis", "Argumentos", "Fuentes", "Estructura",
        "Borradores", "Ideas sueltas"
    )
    ProjectType.OTRO -> listOf("Notas", "Ideas sueltas")
}
