package com.excelsior.escritura.domain.model

data class ClassificationProposal(
    val blockId: String,
    val sourceFragmentId: Long,
    val sourcePage: Int?,
    val segmentOrder: Int,
    val text: String,
    val areaId: Long?,
    val confidence: Double
)
