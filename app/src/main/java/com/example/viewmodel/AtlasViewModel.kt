package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import android.webkit.WebView
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AtlasAiRepository
import com.example.atlas.AtlasHtmlAssembler
import com.example.data.AtlasDatabase
import com.example.data.AtlasDocumentEntity
import com.example.data.AtlasDocumentRepository
import com.example.model.QualityCheckItem
import com.example.model.ReferenceAttachment
import com.example.model.StudyPlan
import com.example.model.SubjectPreset
import com.example.model.ThemeVariant
import com.example.pdf.AtlasPdfEngine
import com.example.pdf.ReferenceDocumentHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

private const val TAG = "AtlasViewModel"

sealed interface PlanUiState {
    data object Idle : PlanUiState
    data object Loading : PlanUiState
    data class Ready(val plan: StudyPlan) : PlanUiState
    data class Error(val message: String) : PlanUiState
}

sealed interface GenerationUiState {
    data object Idle : GenerationUiState
    data class Streaming(
        val charsReceived: Int,
        val svgCount: Int,
        val stageLabel: String
    ) : GenerationUiState
    data class Error(val message: String) : GenerationUiState
}

data class ActiveDocumentState(
    val document: AtlasDocumentEntity,
    val fullHtml: String,
    val htmlVersion: Int = 1,
    val needsAutoPdfRender: Boolean = true,
    val isRenderingPdf: Boolean = false,
    val pdfSizeBytes: Long = 0L,
    val pdfQaPages: List<Bitmap> = emptyList(),
    val isRefining: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
    val qualityChecks: List<QualityCheckItem> = emptyList()
)

data class StudioUiState(
    val selectedSubject: SubjectPreset = SubjectPreset.CHEMISTRY,
    val examLevel: String = SubjectPreset.CHEMISTRY.defaultLevel,
    val topicPrompt: String = "",
    val themeVariant: ThemeVariant = ThemeVariant.DARK_BLUE_PRO,
    val pinnedVisualIds: Set<String> = setOf("mind_map"),
    val attachments: List<ReferenceAttachment> = emptyList(),
    val isImportingAttachment: Boolean = false,
    val planState: PlanUiState = PlanUiState.Idle,
    val generationState: GenerationUiState = GenerationUiState.Idle,
    val activeDocument: ActiveDocumentState? = null,
    val transientToast: String? = null
)

class AtlasViewModel(application: Application) : AndroidViewModel(application) {

    private val aiRepository = AtlasAiRepository(application.applicationContext)
    private val documentRepository = AtlasDocumentRepository(
        context = application.applicationContext,
        dao = AtlasDatabase.getInstance(application.applicationContext).documentDao()
    )

    val savedDocuments: StateFlow<List<AtlasDocumentEntity>> = documentRepository.allDocuments
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _uiState = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    fun selectSubject(subject: SubjectPreset) {
        _uiState.update { state ->
            val currentDefault = state.selectedSubject.defaultLevel
            val updatedLevel = if (state.examLevel.isBlank() || state.examLevel == currentDefault) {
                subject.defaultLevel
            } else {
                state.examLevel
            }
            state.copy(selectedSubject = subject, examLevel = updatedLevel)
        }
    }

    fun updateExamLevel(level: String) {
        _uiState.update { it.copy(examLevel = level) }
    }

    fun updateTopicPrompt(prompt: String) {
        _uiState.update { it.copy(topicPrompt = prompt) }
    }

    fun applySampleTopicForCurrentSubject() {
        _uiState.update { state ->
            state.copy(
                topicPrompt = state.selectedSubject.samplePrompt,
                planState = PlanUiState.Idle,
                generationState = GenerationUiState.Idle
            )
        }
    }

    fun selectThemeVariant(variant: ThemeVariant) {
        _uiState.update { it.copy(themeVariant = variant) }
    }

    fun togglePinnedVisual(visualId: String) {
        _uiState.update { state ->
            val next = if (visualId in state.pinnedVisualIds) {
                state.pinnedVisualIds - visualId
            } else {
                state.pinnedVisualIds + visualId
            }
            state.copy(pinnedVisualIds = next)
        }
    }

    fun importReferenceUri(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isImportingAttachment = true) }
            val imported = ReferenceDocumentHelper.importFromUri(getApplication(), uri)
            if (imported != null) {
                _uiState.update { state ->
                    state.copy(
                        attachments = state.attachments + imported,
                        isImportingAttachment = false,
                        transientToast = "Attached ${imported.displayName}"
                    )
                }
            } else {
                _uiState.update { state ->
                    state.copy(
                        isImportingAttachment = false,
                        transientToast = "Could not read selected file."
                    )
                }
            }
        }
    }

    fun removeAttachment(id: String) {
        _uiState.update { state ->
            state.copy(attachments = state.attachments.filterNot { it.id == id })
        }
    }

    fun clearToast() {
        _uiState.update { it.copy(transientToast = null) }
    }

    fun dismissPlan() {
        _uiState.update { it.copy(planState = PlanUiState.Idle) }
    }

    fun generatePlan() {
        val state = _uiState.value
        val prompt = state.topicPrompt.trim()
        if (prompt.isEmpty() && state.attachments.isEmpty()) {
            _uiState.update {
                it.copy(planState = PlanUiState.Error("Enter a topic prompt or attach a reference document first."))
            }
            return
        }

        val effectiveTopic = prompt.ifEmpty {
            "Complete Visual Notes from attached reference document(s): ${state.attachments.joinToString { it.displayName }}"
        }

        viewModelScope.launch {
            _uiState.update { it.copy(planState = PlanUiState.Loading) }
            try {
                val plan = aiRepository.generateStudyPlan(
                    subject = state.selectedSubject,
                    examLevel = state.examLevel.ifBlank { state.selectedSubject.defaultLevel },
                    topicPrompt = effectiveTopic,
                    pinnedVisualIds = state.pinnedVisualIds,
                    attachments = state.attachments
                )
                _uiState.update { it.copy(planState = PlanUiState.Ready(plan)) }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Study plan generation timed out", e)
                _uiState.update {
                    it.copy(planState = PlanUiState.Error("Planning timed out. Please try again."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Study plan generation failed", e)
                _uiState.update {
                    it.copy(planState = PlanUiState.Error(e.localizedMessage ?: "Failed to build study plan."))
                }
            }
        }
    }

    fun generateVisualNotesDocument(useApprovedPlan: Boolean = true) {
        val state = _uiState.value
        val prompt = state.topicPrompt.trim()
        if (prompt.isEmpty() && state.attachments.isEmpty()) {
            _uiState.update {
                it.copy(generationState = GenerationUiState.Error("Enter a topic prompt or attach a reference PDF/photo first."))
            }
            return
        }

        val approvedPlan = if (useApprovedPlan) {
            (state.planState as? PlanUiState.Ready)?.plan
        } else {
            null
        }

        val effectiveTopic = prompt.ifEmpty {
            "Visual Study Notes from ${state.attachments.joinToString { it.displayName }}"
        }
        val examLevel = state.examLevel.ifBlank { state.selectedSubject.defaultLevel }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    generationState = GenerationUiState.Streaming(
                        charsReceived = 0,
                        svgCount = 0,
                        stageLabel = "Initializing Visual Notes Atlas V2 pipeline..."
                    )
                )
            }

            try {
                val rawFragment = aiRepository.generateVisualNotesHtml(
                    subject = state.selectedSubject,
                    examLevel = examLevel,
                    topicPrompt = effectiveTopic,
                    pinnedVisualIds = state.pinnedVisualIds,
                    approvedPlan = approvedPlan,
                    attachments = state.attachments,
                    onStreamUpdate = { chars, svgs, stage ->
                        _uiState.update { current ->
                            current.copy(
                                generationState = GenerationUiState.Streaming(chars, svgs, stage)
                            )
                        }
                    }
                )

                val cleanedFragment = AtlasHtmlAssembler.cleanFragment(rawFragment)
                val docId = UUID.randomUUID().toString().take(12)
                val title = approvedPlan?.documentTitle?.ifBlank { null }
                    ?: extractTitleFromFragment(cleanedFragment)
                    ?: effectiveTopic.take(54)
                val subtitle = approvedPlan?.subtitle?.ifBlank { null }
                    ?: "${state.selectedSubject.displayName} · Visual Diagrams, Tables & Exam POV"
                val refNames = state.attachments.map { it.displayName }

                val fullHtml = AtlasHtmlAssembler.assembleFullDocument(
                    title = title,
                    subtitle = subtitle,
                    subject = state.selectedSubject.displayName,
                    examLevel = examLevel,
                    bodyFragmentHtml = cleanedFragment,
                    themeVariant = state.themeVariant,
                    referenceNames = refNames
                )

                val htmlFile = documentRepository.saveHtmlFile(docId, fullHtml)
                val svgCount = AtlasHtmlAssembler.countSvgDiagrams(cleanedFragment)
                val tableCount = AtlasHtmlAssembler.countTables(cleanedFragment)
                val boxCount = AtlasHtmlAssembler.countCalloutBoxes(cleanedFragment)

                val entity = AtlasDocumentEntity(
                    id = docId,
                    title = title,
                    subtitle = subtitle,
                    subjectKey = state.selectedSubject.name,
                    examLevel = examLevel,
                    topicPrompt = effectiveTopic,
                    themeVariantKey = state.themeVariant.name,
                    bodyFragmentHtml = cleanedFragment,
                    htmlFilePath = htmlFile.absolutePath,
                    pdfFilePath = null,
                    pageCount = 0,
                    svgCount = svgCount,
                    tableCount = tableCount,
                    boxCount = boxCount,
                    referenceNamesCsv = refNames.joinToString("|")
                )

                documentRepository.upsert(entity)

                _uiState.update { current ->
                    current.copy(
                        generationState = GenerationUiState.Idle,
                        activeDocument = ActiveDocumentState(
                            document = entity,
                            fullHtml = fullHtml,
                            htmlVersion = 1,
                            needsAutoPdfRender = true,
                            isRenderingPdf = false,
                            qualityChecks = buildQualityChecks(entity, pdfRendered = false)
                        )
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Visual notes generation timed out", e)
                _uiState.update {
                    it.copy(
                        generationState = GenerationUiState.Error(
                            "Generation timed out. Try a more focused chapter topic or use Plan First."
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Visual notes generation failed", e)
                _uiState.update {
                    it.copy(
                        generationState = GenerationUiState.Error(
                            e.localizedMessage ?: "Failed to generate visual notes."
                        )
                    )
                }
            }
        }
    }

    fun renderActiveDocumentToPdf(webView: WebView) {
        val active = _uiState.value.activeDocument ?: return
        if (active.isRenderingPdf) return

        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    activeDocument = state.activeDocument?.copy(
                        isRenderingPdf = true,
                        needsAutoPdfRender = false,
                        errorMessage = null,
                        statusMessage = "Paginating A4 pages & rendering dark-theme PDF..."
                    )
                )
            }

            try {
                val doc = active.document
                val subject = runCatching { SubjectPreset.valueOf(doc.subjectKey) }
                    .getOrDefault(SubjectPreset.GENERAL_ACADEMIC)
                val theme = runCatching { ThemeVariant.valueOf(doc.themeVariantKey) }
                    .getOrDefault(ThemeVariant.DARK_BLUE_PRO)

                val outFile = documentRepository.targetPdfFile(doc.id)
                val renderResult = AtlasPdfEngine.renderWebViewToA4Pdf(
                    webView = webView,
                    outputFile = outFile,
                    subjectHeader = subject.displayName,
                    themeVariant = theme
                )

                val updatedEntity = doc.copy(
                    pdfFilePath = renderResult.pdfFile.absolutePath,
                    pageCount = renderResult.pageCount,
                    updatedAt = System.currentTimeMillis()
                )
                documentRepository.upsert(updatedEntity)

                val qaPages = AtlasPdfEngine.rasterizePdfForVisualQa(renderResult.pdfFile)

                _uiState.update { state ->
                    state.copy(
                        activeDocument = state.activeDocument?.copy(
                            document = updatedEntity,
                            isRenderingPdf = false,
                            pdfSizeBytes = renderResult.fileSizeBytes,
                            pdfQaPages = qaPages,
                            statusMessage = "A4 PDF ready · ${renderResult.pageCount} pages (${ReferenceDocumentHelper.formatBytes(renderResult.fileSizeBytes)})",
                            qualityChecks = buildQualityChecks(updatedEntity, pdfRendered = true)
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Direct PDF rendering failed", e)
                _uiState.update { state ->
                    state.copy(
                        activeDocument = state.activeDocument?.copy(
                            isRenderingPdf = false,
                            errorMessage = e.localizedMessage ?: "PDF rendering failed."
                        )
                    )
                }
            }
        }
    }

    fun toggleActiveDocumentTheme() {
        val active = _uiState.value.activeDocument ?: return
        viewModelScope.launch {
            val doc = active.document
            val currentTheme = runCatching { ThemeVariant.valueOf(doc.themeVariantKey) }
                .getOrDefault(ThemeVariant.DARK_BLUE_PRO)
            val nextTheme = if (currentTheme == ThemeVariant.DARK_BLUE_PRO) {
                ThemeVariant.INK_SAVER_LIGHT
            } else {
                ThemeVariant.DARK_BLUE_PRO
            }
            val subject = runCatching { SubjectPreset.valueOf(doc.subjectKey) }
                .getOrDefault(SubjectPreset.GENERAL_ACADEMIC)
            val refNames = doc.referenceNamesCsv.split("|").filter { it.isNotBlank() }

            val rebuiltHtml = AtlasHtmlAssembler.assembleFullDocument(
                title = doc.title,
                subtitle = doc.subtitle,
                subject = subject.displayName,
                examLevel = doc.examLevel,
                bodyFragmentHtml = doc.bodyFragmentHtml,
                themeVariant = nextTheme,
                referenceNames = refNames
            )
            val htmlFile = documentRepository.saveHtmlFile(doc.id, rebuiltHtml)
            val updated = doc.copy(
                themeVariantKey = nextTheme.name,
                htmlFilePath = htmlFile.absolutePath,
                updatedAt = System.currentTimeMillis()
            )
            documentRepository.upsert(updated)

            _uiState.update { state ->
                state.copy(
                    activeDocument = state.activeDocument?.copy(
                        document = updated,
                        fullHtml = rebuiltHtml,
                        htmlVersion = active.htmlVersion + 1,
                        needsAutoPdfRender = true,
                        statusMessage = "Switched to ${nextTheme.label} · Re-rendering PDF...",
                        qualityChecks = buildQualityChecks(updated, pdfRendered = false)
                    )
                )
            }
        }
    }

    fun appendDiagramOrRefinement(instruction: String, selectedVisualId: String?) {
        val active = _uiState.value.activeDocument ?: return
        if (instruction.isBlank() || active.isRefining) return

        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    activeDocument = state.activeDocument?.copy(
                        isRefining = true,
                        errorMessage = null,
                        statusMessage = "Generating bespoke inline SVG visual section..."
                    )
                )
            }

            try {
                val doc = active.document
                val subject = runCatching { SubjectPreset.valueOf(doc.subjectKey) }
                    .getOrDefault(SubjectPreset.GENERAL_ACADEMIC)
                val theme = runCatching { ThemeVariant.valueOf(doc.themeVariantKey) }
                    .getOrDefault(ThemeVariant.DARK_BLUE_PRO)

                val additionRaw = aiRepository.generateAddOnVisualOrRefinement(
                    subject = subject,
                    existingTopic = doc.title,
                    instruction = instruction,
                    selectedVisualId = selectedVisualId,
                    attachments = _uiState.value.attachments
                )
                val additionClean = AtlasHtmlAssembler.cleanFragment(additionRaw)
                val combinedBody = doc.bodyFragmentHtml + "\n<section class=\"atlas-addon\">\n" + additionClean + "\n</section>"
                val refNames = doc.referenceNamesCsv.split("|").filter { it.isNotBlank() }

                val rebuiltHtml = AtlasHtmlAssembler.assembleFullDocument(
                    title = doc.title,
                    subtitle = doc.subtitle,
                    subject = subject.displayName,
                    examLevel = doc.examLevel,
                    bodyFragmentHtml = combinedBody,
                    themeVariant = theme,
                    referenceNames = refNames
                )

                val htmlFile = documentRepository.saveHtmlFile(doc.id, rebuiltHtml)
                val updated = doc.copy(
                    bodyFragmentHtml = combinedBody,
                    htmlFilePath = htmlFile.absolutePath,
                    svgCount = AtlasHtmlAssembler.countSvgDiagrams(combinedBody),
                    tableCount = AtlasHtmlAssembler.countTables(combinedBody),
                    boxCount = AtlasHtmlAssembler.countCalloutBoxes(combinedBody),
                    updatedAt = System.currentTimeMillis()
                )
                documentRepository.upsert(updated)

                _uiState.update { state ->
                    state.copy(
                        activeDocument = state.activeDocument?.copy(
                            document = updated,
                            fullHtml = rebuiltHtml,
                            htmlVersion = active.htmlVersion + 1,
                            needsAutoPdfRender = true,
                            isRefining = false,
                            statusMessage = "Added new visual section · Updating A4 PDF...",
                            qualityChecks = buildQualityChecks(updated, pdfRendered = false)
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Add-on diagram generation failed", e)
                _uiState.update { state ->
                    state.copy(
                        activeDocument = state.activeDocument?.copy(
                            isRefining = false,
                            errorMessage = e.localizedMessage ?: "Failed to add visual section."
                        )
                    )
                }
            }
        }
    }

    fun openSavedDocument(entity: AtlasDocumentEntity) {
        viewModelScope.launch {
            val savedHtml = documentRepository.readHtmlFile(entity.htmlFilePath)
            val fullHtml = savedHtml ?: run {
                val subject = runCatching { SubjectPreset.valueOf(entity.subjectKey) }
                    .getOrDefault(SubjectPreset.GENERAL_ACADEMIC)
                val theme = runCatching { ThemeVariant.valueOf(entity.themeVariantKey) }
                    .getOrDefault(ThemeVariant.DARK_BLUE_PRO)
                val refs = entity.referenceNamesCsv.split("|").filter { it.isNotBlank() }
                AtlasHtmlAssembler.assembleFullDocument(
                    title = entity.title,
                    subtitle = entity.subtitle,
                    subject = subject.displayName,
                    examLevel = entity.examLevel,
                    bodyFragmentHtml = entity.bodyFragmentHtml,
                    themeVariant = theme,
                    referenceNames = refs
                )
            }

            val pdfFile = entity.pdfFilePath?.let { File(it) }?.takeIf { it.exists() }
            val qaPages = if (pdfFile != null) {
                AtlasPdfEngine.rasterizePdfForVisualQa(pdfFile)
            } else {
                emptyList()
            }

            _uiState.update { state ->
                state.copy(
                    activeDocument = ActiveDocumentState(
                        document = entity,
                        fullHtml = fullHtml,
                        htmlVersion = 1,
                        needsAutoPdfRender = pdfFile == null,
                        isRenderingPdf = false,
                        pdfSizeBytes = pdfFile?.length() ?: 0L,
                        pdfQaPages = qaPages,
                        statusMessage = if (pdfFile != null) {
                            "A4 PDF ready · ${entity.pageCount} pages (${ReferenceDocumentHelper.formatBytes(pdfFile.length())})"
                        } else {
                            "Preparing A4 PDF render..."
                        },
                        qualityChecks = buildQualityChecks(entity, pdfRendered = pdfFile != null)
                    )
                )
            }
        }
    }

    fun closeActiveDocument() {
        _uiState.update { it.copy(activeDocument = null) }
    }

    fun deleteSavedDocument(entity: AtlasDocumentEntity) {
        viewModelScope.launch {
            documentRepository.deleteDocument(entity)
            _uiState.update { state ->
                val activeCleared = if (state.activeDocument?.document?.id == entity.id) {
                    null
                } else {
                    state.activeDocument
                }
                state.copy(
                    activeDocument = activeCleared,
                    transientToast = "Deleted ${entity.title}"
                )
            }
        }
    }

    fun exportActivePdfToUri(destinationUri: Uri) {
        val pdfPath = _uiState.value.activeDocument?.document?.pdfFilePath ?: return
        val file = File(pdfPath)
        if (!file.exists()) return
        viewModelScope.launch {
            val ok = AtlasPdfEngine.copyFileToUri(getApplication(), file, destinationUri)
            _uiState.update {
                it.copy(
                    transientToast = if (ok) "Saved A4 PDF to your device." else "Could not save PDF file."
                )
            }
        }
    }

    fun exportActiveHtmlToUri(destinationUri: Uri) {
        val htmlPath = _uiState.value.activeDocument?.document?.htmlFilePath ?: return
        val file = File(htmlPath)
        if (!file.exists()) return
        viewModelScope.launch {
            val ok = AtlasPdfEngine.copyFileToUri(getApplication(), file, destinationUri)
            _uiState.update {
                it.copy(
                    transientToast = if (ok) "Exported self-contained HTML file." else "Could not export HTML file."
                )
            }
        }
    }

    private fun extractTitleFromFragment(html: String): String? {
        val match = Regex("<h1[^>]*>(.*?)</h1>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
            .find(html) ?: return null
        return match.groupValues[1]
            .replace(Regex("<[^>]+>"), "")
            .replace("&amp;", "&")
            .trim()
            .takeIf { it.isNotBlank() }
    }

    private fun buildQualityChecks(
        entity: AtlasDocumentEntity,
        pdfRendered: Boolean
    ): List<QualityCheckItem> {
        val isDark = entity.themeVariantKey == ThemeVariant.DARK_BLUE_PRO.name
        val hasMarks = entity.bodyFragmentHtml.contains("class=\"marks\"", ignoreCase = true) ||
            entity.bodyFragmentHtml.contains("class='marks'", ignoreCase = true)
        val hasExamFocus = entity.bodyFragmentHtml.contains("qbank", ignoreCase = true) ||
            entity.bodyFragmentHtml.contains("exam", ignoreCase = true)
        return listOf(
            QualityCheckItem(
                id = "dark_bg",
                label = if (isDark) "Dark Blue Pro #0B0D12 page fill" else "Ink-Saver Light A4 page fill",
                detail = "Full-bleed canvas background applied on every A4 page",
                passed = true
            ),
            QualityCheckItem(
                id = "svg_count",
                label = "Vector inline SVG diagrams (${entity.svgCount})",
                detail = "Crisp zoomable diagrams coded inline inside dark panels",
                passed = entity.svgCount >= 2
            ),
            QualityCheckItem(
                id = "tables_boxes",
                label = "Structured tables (${entity.tableCount}) & callout boxes (${entity.boxCount})",
                detail = "Definition, Exam POV, Memory Trick, and comparison tables",
                passed = entity.boxCount >= 2
            ),
            QualityCheckItem(
                id = "marks_exam",
                label = "Exam marks tags & Exam Focus layer",
                detail = "2M / 5M / 10M badges and answer skeletons",
                passed = hasMarks || hasExamFocus
            ),
            QualityCheckItem(
                id = "pdf_rendered",
                label = if (pdfRendered) "Direct A4 PDF compiled (${entity.pageCount} pages)" else "Compiling A4 PDF...",
                detail = "Smart pagination avoids splitting diagrams or tables across pages",
                passed = pdfRendered
            )
        )
    }
}
