package com.excelsior.escritura.domain.usecase

import com.excelsior.escritura.data.importer.TextSegmenter
import com.excelsior.escritura.data.local.AreaEntity
import com.excelsior.escritura.data.local.FragmentEntity
import com.excelsior.escritura.data.remote.AiClassificationClient
import com.excelsior.escritura.data.remote.ClassificationBlock
import com.excelsior.escritura.domain.model.ClassificationProposal
import com.excelsior.escritura.domain.model.ProjectType

class ClassifyFragments(private val client: AiClassificationClient) {
    suspend operator fun invoke(
        endpoint: String,
        projectType: ProjectType,
        fragments: List<FragmentEntity>,
        areas: List<AreaEntity>,
        onProgress: (completed: Int, total: Int) -> Unit
    ): List<ClassificationProposal> {
        val blocks = fragments.flatMap { fragment ->
            TextSegmenter.split(fragment.text).mapIndexed { index, text ->
                ClassificationBlock(
                    id = "${fragment.id}:$index",
                    sourceFragmentId = fragment.id,
                    sourcePage = fragment.sourcePage,
                    segmentOrder = index,
                    text = text
                )
            }
        }
        require(blocks.isNotEmpty()) { "No hay texto para clasificar." }
        val batches = makeBatches(blocks)
        val blockById = blocks.associateBy { it.id }
        val proposals = mutableListOf<ClassificationProposal>()
        batches.forEachIndexed { index, batch ->
            val assignments = client.classify(endpoint, projectType, batch, areas)
            assignments.forEach { assignment ->
                val block = blockById.getValue(assignment.blockId)
                proposals += ClassificationProposal(
                    blockId = block.id,
                    sourceFragmentId = block.sourceFragmentId,
                    sourcePage = block.sourcePage,
                    segmentOrder = block.segmentOrder,
                    text = block.text,
                    areaId = assignment.areaId,
                    confidence = assignment.confidence
                )
            }
            onProgress(index + 1, batches.size)
        }
        return proposals
    }

    private fun makeBatches(blocks: List<ClassificationBlock>): List<List<ClassificationBlock>> {
        val result = mutableListOf<List<ClassificationBlock>>()
        var current = mutableListOf<ClassificationBlock>()
        var currentCharacters = 0
        blocks.forEach { block ->
            if (current.isNotEmpty() &&
                (current.size == MAX_BLOCKS_PER_REQUEST ||
                    currentCharacters + block.text.length > MAX_CHARACTERS_PER_REQUEST)
            ) {
                result += current
                current = mutableListOf()
                currentCharacters = 0
            }
            current += block
            currentCharacters += block.text.length
        }
        if (current.isNotEmpty()) result += current
        return result
    }

    private companion object {
        const val MAX_BLOCKS_PER_REQUEST = 20
        const val MAX_CHARACTERS_PER_REQUEST = 24_000
    }
}
