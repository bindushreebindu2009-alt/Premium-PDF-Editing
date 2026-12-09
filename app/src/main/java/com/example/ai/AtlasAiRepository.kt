package com.example.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.example.atlas.VisualAtlasCatalog
import com.example.model.AttachmentKind
import com.example.model.PlanChapter
import com.example.model.PlanSubtopic
import com.example.model.ReferenceAttachment
import com.example.model.StudyPlan
import com.example.model.SubjectPreset
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.io.ByteArrayOutputStream

private const val TAG = "AtlasAiRepository"
private const val PRIMARY_PLAN_TIMEOUT_MS = 25_000L
private const val FALLBACK_PLAN_TIMEOUT_MS = 35_000L
private const val PRIMARY_HTML_TIMEOUT_MS = 30_000L
private const val FALLBACK_HTML_TIMEOUT_MS = 30_000L
private const val MAX_INLINE_PAYLOAD_BYTES = 18 * 1024 * 1024 // Safe margin under 20MB limit

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class AtlasAiRepository(private val appContext: Context) {

    private val planSchema = Schema.obj(
        properties = mapOf(
            "documentTitle" to Schema.string("Concise academic title for the notes cover page"),
            "subtitle" to Schema.string("One-line subtitle describing the visual scope"),
            "chapters" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "chapterTitle" to Schema.string("Chapter heading (h1)"),
                        "subtopics" to Schema.array(
                            items = Schema.obj(
                                properties = mapOf(
                                    "title" to Schema.string("Subtopic heading (h2)"),
                                    "marksTag" to Schema.enumeration(listOf("2M", "5M", "10M"), "Likely exam marks"),
                                    "visualType" to Schema.string("Chosen Atlas V2 visual type (e.g. Phase diagram, Two-pathway converging flow, Labelled structure, 2x2 matrix)"),
                                    "figureCaption" to Schema.string("Numbered figure caption, e.g. Fig. 1.1 ...")
                                )
                            )
                        )
                    )
                ),
                description = "1 to 3 focused chapters mapping every topic and syllabus line"
            )
        )
    )

    private fun planConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = planSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryPlanModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = planConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackPlanModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = planConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun htmlSystemInstruction(): Content = content {
        text(
            """
            You are a senior university professor, exam paper setter, and scientific information designer implementing THE VISUAL NOTES ATLAS V2 (Dark Blue Pro Theme).
            Your job is to output ONLY clean inner HTML fragments (NO <!DOCTYPE>, NO <html>, NO <head>, NO <body>, NO <style>, NO markdown code fences) that render inside the Atlas V2 Dark Blue Pro stylesheet.

            STRICT HTML CLASSES AVAILABLE:
            - <h1>Chapter Title</h1> (first chapter uses <h1 class="nobreak">...</h1>)
            - <h2>Subtopic Title <span class="marks">10M</span></h2> (always include 2M, 5M, or 10M pill)
            - <h3>Sub-heading</h3>
            - <div class="box def">One or two concise textbook definition lines.</div>
            - <div class="box formula">Centered formula or equation</div>
            - <div class="box exam">Answer skeleton, marks split, keywords that earn marks.</div>
            - <div class="box tip">Short mnemonic / memory trick.</div>
            - <div class="box eg">Worked numerical or real-world example.</div>
            - <div class="box mistake">Common exam mistake to avoid.</div>
            - <div class="box qbank">Repeated 2M, 5M, and 10M exam questions.</div>
            - <table><thead><tr>...</tr></thead><tbody><tr>...</tr></tbody></table> (for classifications, comparisons, quick revision)
            - <figure class="panel"><svg viewBox="0 0 680 H" xmlns="http://www.w3.org/2000/svg">...</svg><figcaption>Fig. 1.1 ...</figcaption></figure>

            STRICT INLINE SVG VISUAL RULES (TOP-LEVEL VISUAL EXPLANATION):
            1. Every SVG MUST have viewBox="0 0 680 H" (choose H between 220 and 420 to fit cleanly without clipping) and a dark background rect <rect width="680" height="H" rx="8" fill="#0f1420"/>.
            2. Follow the EXACT 8-colour Atlas Diagram Code:
               - Blue #6ea2ff = main flow / normal step / primary structure outline
               - Light blue #9fb4ff = arrows, labels, leader lines, axes
               - Gold #ffd24d = key result, enzyme, catalyst, checkpoint, remember this
               - Teal #4fe0bd = product, output, new strand, healthy
               - Pink #ff7aa8 = alternate pathway, disease, second host
               - Orange #ffa94d = energy, phosphate, heat
               - Violet #b59bff = secondary label, minor feature
               - Magenta #ff4fd8 = curved electron-pushing arrows (chemistry)
               - Box fill #13203d, rx="8", stroke-width="1.5", crisp white/light text (#e8ecf4 or #ffffff), font-family="Inter, DejaVu Sans, sans-serif", font-size 11 to 13px (NEVER below 9.5px).
            3. NEVER overlap text labels or clip text outside x=12..668. Always draw filled polygon arrowheads on every arrow.
            4. NEVER use emoji, clip art, external URLs, or <img> tags. Draw EVERYTHING as rich inline vector SVG!
            5. Follow this content order per subtopic:
               Definition box -> Intro -> Labelled inline SVG figure(s) -> Numbered explanation points (each starting with <strong>bold keyword</strong>) -> Equations/tables/differentiate table -> Exam POV box -> Memory trick box when helpful.
            6. End every chapter with:
               - A radial Chapter Mind Map inline SVG (central circle #1b3270 with 5-6 coloured curved branches and leaf keywords)
               - An Exam Focus <div class="box qbank"> with 2M, 5M, 10M questions
               - A Quick Revision table (Term | One-line Meaning | Key Tag).
            """.trimIndent()
        )
    }

    private fun createHtmlModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = htmlSystemInstruction(),
            generationConfig = generationConfig {
                temperature = 0.45f
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryHtmlModel by lazy {
        createHtmlModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackHtmlModel by lazy {
        createHtmlModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        primaryTimeoutMs: Long,
        fallbackTimeoutMs: Long,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(primaryTimeoutMs) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${primaryTimeoutMs}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(fallbackTimeoutMs) { block(fallback) }
    }

    suspend fun generateStudyPlan(
        subject: SubjectPreset,
        examLevel: String,
        topicPrompt: String,
        pinnedVisualIds: Set<String>,
        attachments: List<ReferenceAttachment>
    ): StudyPlan {
        val pinnedNames = VisualAtlasCatalog.visuals
            .filter { it.id in pinnedVisualIds }
            .map { it.name }

        val promptText = buildString {
            appendLine("Create a structured Visual Notes Atlas V2 study plan for:")
            appendLine("Subject: ${subject.displayName}")
            appendLine("Level / Exam Pattern: $examLevel")
            appendLine("Topic / Syllabus Prompt: $topicPrompt")
            if (pinnedNames.isNotEmpty()) {
                appendLine("User-Pinned Visual Types (MUST include): ${pinnedNames.joinToString(", ")}")
            }
            appendLine(subject.visualRules)
            if (attachments.isNotEmpty()) {
                appendLine("Use the attached reference document(s) as primary authoritative ground truth; ensure every syllabus line or key concept in the references is mapped.")
            }
            appendLine("Produce 1 to 2 focused chapters with 2 to 4 subtopics each. Every subtopic gets a marksTag (2M/5M/10M) and the best matching Atlas visualType + numbered figureCaption.")
        }

        val inputContent = buildMultimodalContent(promptText, attachments)

        val jsonString = runWithFallback(
            primary = primaryPlanModel,
            fallback = fallbackPlanModel,
            primaryTimeoutMs = PRIMARY_PLAN_TIMEOUT_MS,
            fallbackTimeoutMs = FALLBACK_PLAN_TIMEOUT_MS
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(inputContent).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Model returned an empty study plan.")
        }

        val root = JSONObject(jsonString)
        val docTitle = root.optString("documentTitle", topicPrompt.take(48))
        val subtitle = root.optString("subtitle", "${subject.displayName} Visual Exam Notes")
        val chaptersArray = root.getJSONArray("chapters")
        val chapters = (0 until chaptersArray.length()).map { cIdx ->
            val cObj = chaptersArray.getJSONObject(cIdx)
            val subArray = cObj.getJSONArray("subtopics")
            val subtopics = (0 until subArray.length()).map { sIdx ->
                val sObj = subArray.getJSONObject(sIdx)
                PlanSubtopic(
                    title = sObj.getString("title"),
                    marksTag = sObj.optString("marksTag", "5M"),
                    visualType = sObj.optString("visualType", "Labelled Structure"),
                    figureCaption = sObj.optString("figureCaption", "Fig. ${cIdx + 1}.${sIdx + 1}")
                )
            }
            PlanChapter(
                chapterTitle = cObj.getString("chapterTitle"),
                subtopics = subtopics
            )
        }
        return StudyPlan(docTitle, subtitle, chapters)
    }

    suspend fun generateVisualNotesHtml(
        subject: SubjectPreset,
        examLevel: String,
        topicPrompt: String,
        pinnedVisualIds: Set<String>,
        approvedPlan: StudyPlan?,
        attachments: List<ReferenceAttachment>,
        onStreamUpdate: (accumulatedChars: Int, svgCount: Int, stageLabel: String) -> Unit
    ): String {
        val pinnedSpecs = VisualAtlasCatalog.visuals.filter { it.id in pinnedVisualIds }
        val promptText = buildString {
            appendLine("BUILD COMPLETE VISUAL NOTES ATLAS V2 INNER HTML + INLINE SVG DIAGRAMS.")
            appendLine("Subject: ${subject.displayName}")
            appendLine("Level / Pattern: $examLevel")
            appendLine("Topic / Syllabus Prompt: $topicPrompt")
            appendLine()
            appendLine(subject.visualRules)
            appendLine()
            if (pinnedSpecs.isNotEmpty()) {
                appendLine("USER-REQUESTED VISUAL TYPES (MUST DRAW EACH AS RICH INLINE SVG):")
                pinnedSpecs.forEach { spec ->
                    appendLine("- ${spec.name}: ${spec.addOnPrompt}")
                }
                appendLine()
            }
            if (approvedPlan != null) {
                appendLine("FOLLOW THIS APPROVED CHAPTER & FIGURE PLAN EXACTLY:")
                approvedPlan.chapters.forEachIndexed { idx, ch ->
                    appendLine("Chapter ${idx + 1}: ${ch.chapterTitle}")
                    ch.subtopics.forEach { st ->
                        appendLine("  * ${st.title} [${st.marksTag}] -> Visual: ${st.visualType} (${st.figureCaption})")
                    }
                }
                appendLine()
            } else {
                appendLine("Organise into 1-2 crisp chapters (<h1 class=\"nobreak\"> for the first chapter) with 3-4 deeply explained subtopics (<h2> with <span class=\"marks\">5M</span> or 10M).")
            }
            if (attachments.isNotEmpty()) {
                appendLine("REFERENCE DOCUMENTS ATTACHED: Ground your definitions, equations, terminology, values, and diagram labels faithfully in the attached reference document(s). If any uncertain value needs textbook verification, tag it '(verify in textbook)'.")
            }
            appendLine()
            appendLine("REQUIREMENTS CHECKLIST:")
            appendLine("1. Draw AT LEAST 3 to 5 genuinely rich, publication-grade inline <svg viewBox=\"0 0 680 H\"> diagrams (including a 6-branch radial Chapter Mind Map at the end and a 10M Answer Skeleton or Comparison Card where appropriate).")
            appendLine("2. Every diagram must sit inside <figure class=\"panel\">...<figcaption>Fig. X.Y ...</figcaption></figure> with zero overlapping labels and crisp high-contrast colours on #0f1420.")
            appendLine("3. Include Definition, Formula (if relevant), Exam POV, Memory Trick, Common Mistake, and Likely Questions boxes, plus at least one rounded Comparison Table and an end-of-chapter Quick Revision Table.")
            appendLine("4. Output ONLY the clean inner HTML starting directly with <h1 class=\"nobreak\">...</h1>. No markdown fences.")
        }

        val inputContent = buildMultimodalContent(promptText, attachments)

        return runWithFallback(
            primary = primaryHtmlModel,
            fallback = fallbackHtmlModel,
            primaryTimeoutMs = PRIMARY_HTML_TIMEOUT_MS,
            fallbackTimeoutMs = FALLBACK_HTML_TIMEOUT_MS
        ) { model ->
            val buffer = StringBuilder()
            var lastEmitLen = 0
            model.generateContentStream(inputContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    if (buffer.length - lastEmitLen >= 180) {
                        lastEmitLen = buffer.length
                        val current = buffer.toString()
                        val svgs = Regex("<svg\\b", RegexOption.IGNORE_CASE).findAll(current).count()
                        val stage = when {
                            current.contains("qbank", ignoreCase = true) -> "Finalizing Exam Focus & Quick Revision..."
                            svgs >= 3 -> "Drawing diagram #$svgs & Exam POV boxes..."
                            svgs >= 1 -> "Coding inline SVG diagram #$svgs..."
                            current.contains("<h2", ignoreCase = true) -> "Writing definitions & structured subtopics..."
                            else -> "Structuring chapters & visual layout..."
                        }
                        onStreamUpdate(buffer.length, svgs, stage)
                    }
                }
            }
            val finalStr = buffer.toString()
            if (finalStr.isBlank()) {
                throw IllegalStateException("Gemini returned an empty notes document.")
            }
            finalStr
        }
    }

    suspend fun generateAddOnVisualOrRefinement(
        subject: SubjectPreset,
        existingTopic: String,
        instruction: String,
        selectedVisualId: String?,
        attachments: List<ReferenceAttachment>
    ): String {
        val addOnSpec = VisualAtlasCatalog.visuals.find { it.id == selectedVisualId }
        val promptText = buildString {
            appendLine("Generate ONE new self-contained visual study section (HTML fragment) to append to existing Visual Notes Atlas V2 notes on: $existingTopic (${subject.displayName}).")
            appendLine("User refinement / addition request: $instruction")
            if (addOnSpec != null) {
                appendLine("Required Visual Template (${addOnSpec.name}): ${addOnSpec.addOnPrompt}")
            }
            appendLine("Output ONLY an inner HTML fragment containing:")
            appendLine("1. <h2>Section Title <span class=\"marks\">5M</span></h2>")
            appendLine("2. A crisp <figure class=\"panel\"><svg viewBox=\"0 0 680 H\" xmlns=\"http://www.w3.org/2000/svg\">...</svg><figcaption>Fig. Extra ...</figcaption></figure> with zero label overlaps on #0f1420.")
            appendLine("3. Concise bullet takeaways + an <div class=\"box exam\">Exam POV</div> or <div class=\"box tip\">Memory Trick</div>.")
            appendLine("No markdown code fences, no <html>/<body> wrappers.")
        }

        val inputContent = buildMultimodalContent(promptText, attachments.take(2))
        return runWithFallback(
            primary = primaryHtmlModel,
            fallback = fallbackHtmlModel,
            primaryTimeoutMs = PRIMARY_PLAN_TIMEOUT_MS,
            fallbackTimeoutMs = FALLBACK_PLAN_TIMEOUT_MS
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(inputContent).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
    }

    private suspend fun buildMultimodalContent(
        promptText: String,
        attachments: List<ReferenceAttachment>
    ): Content = withContext(Dispatchers.IO) {
        var totalInlineBytes = 0L
        val decodedParts = mutableListOf<Any>()

        for (att in attachments) {
            val uri = Uri.parse(att.uriString)
            when (att.kind) {
                AttachmentKind.TEXT -> {
                    val textContent = appContext.contentResolver.openInputStream(uri)?.use { stream ->
                        stream.bufferedReader().readText().take(28_000)
                    }
                    if (!textContent.isNullOrBlank()) {
                        decodedParts.add("\n--- REFERENCE TEXT FILE: ${att.displayName} ---\n$textContent\n--- END REFERENCE ---\n")
                    }
                }
                AttachmentKind.PDF -> {
                    val bytes = appContext.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    if (bytes != null && bytes.isNotEmpty()) {
                        if (totalInlineBytes + bytes.size <= MAX_INLINE_PAYLOAD_BYTES) {
                            totalInlineBytes += bytes.size
                            decodedParts.add(Pair(bytes, "application/pdf"))
                        } else {
                            Log.w(TAG, "Skipping PDF ${att.displayName}: exceeds 18MB inline safety budget.")
                        }
                    }
                }
                AttachmentKind.IMAGE -> {
                    val bitmap = decodeScaledBitmap(uri, maxDim = 1400)
                    if (bitmap != null) {
                        val compressedSize = estimateJpegSize(bitmap)
                        if (totalInlineBytes + compressedSize <= MAX_INLINE_PAYLOAD_BYTES) {
                            totalInlineBytes += compressedSize
                            decodedParts.add(bitmap)
                        }
                    }
                }
            }
        }

        content {
            text(promptText)
            for (part in decodedParts) {
                when (part) {
                    is String -> text(part)
                    is Bitmap -> image(part)
                    is Pair<*, *> -> {
                        val bytes = part.first as ByteArray
                        val mime = part.second as String
                        inlineData(bytes, mime)
                    }
                }
            }
        }
    }

    private fun decodeScaledBitmap(uri: Uri, maxDim: Int): Bitmap? {
        return try {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            appContext.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            }
            var sampleSize = 1
            while (opts.outWidth / sampleSize > maxDim || opts.outHeight / sampleSize > maxDim) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            appContext.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to decode reference image bitmap", e)
            null
        }
    }

    private fun estimateJpegSize(bitmap: Bitmap): Long {
        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 82, baos)
        return baos.size().toLong()
    }
}
