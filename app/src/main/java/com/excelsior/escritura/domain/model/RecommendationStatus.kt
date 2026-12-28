package com.excelsior.escritura.domain.model

enum class RecommendationStatus(val label: String) {
    PENDING("Pendiente"),
    SNOOZED("Pospuesta"),
    DELETED("Eliminada"),
    COMPLETED("Completada");

    companion object {
        fun fromStoredValue(value: String): RecommendationStatus =
            entries.firstOrNull { it.name == value } ?: PENDING
    }
}
