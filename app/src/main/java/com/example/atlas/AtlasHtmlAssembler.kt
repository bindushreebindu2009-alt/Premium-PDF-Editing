package com.example.atlas

import com.example.model.ThemeVariant

/**
 * Wraps AI-generated semantic HTML + inline SVG chapters into a complete, self-contained
 * Visual Notes Atlas V2 HTML document with exact Dark Blue Pro CSS (or optional Ink-Saver Light)
 * and deterministic JavaScript smart-pagination so A4 PDF rendering never slices diagrams or tables.
 */
object AtlasHtmlAssembler {

    fun cleanFragment(raw: String): String {
        var text = raw.trim()
        // Strip accidental markdown fences if model emits them
        if (text.startsWith("```")) {
            val firstNewline = text.indexOf('\n')
            if (firstNewline != -1) {
                text = text.substring(firstNewline + 1)
            }
            if (text.endsWith("```")) {
                text = text.removeSuffix("```").trim()
            }
        }
        // If full HTML document was emitted, extract <body> inner HTML
        val bodyOpen = Regex("<body[^>]*>", RegexOption.IGNORE_CASE).find(text)
        val bodyClose = Regex("</body>", RegexOption.IGNORE_CASE).find(text)
        if (bodyOpen != null && bodyClose != null && bodyClose.range.first > bodyOpen.range.last) {
            text = text.substring(bodyOpen.range.last + 1, bodyClose.range.first).trim()
        }
        return text
    }

    fun countSvgDiagrams(html: String): Int {
        return Regex("<svg\\b", RegexOption.IGNORE_CASE).findAll(html).count()
    }

    fun countTables(html: String): Int {
        return Regex("<table\\b", RegexOption.IGNORE_CASE).findAll(html).count()
    }

    fun countCalloutBoxes(html: String): Int {
        return Regex("class\\s*=\\s*[\"'][^\"']*\\bbox\\b", RegexOption.IGNORE_CASE).findAll(html).count()
    }

    fun assembleFullDocument(
        title: String,
        subtitle: String,
        subject: String,
        examLevel: String,
        bodyFragmentHtml: String,
        themeVariant: ThemeVariant = ThemeVariant.DARK_BLUE_PRO,
        referenceNames: List<String> = emptyList()
    ): String {
        val cleanedBody = cleanFragment(bodyFragmentHtml)
        val tocEntries = extractHeadings(cleanedBody)
        val enrichedBody = injectHeadingIds(cleanedBody)
        val css = if (themeVariant == ThemeVariant.DARK_BLUE_PRO) darkBlueProCss() else inkSaverLightCss()
        val coverSvg = buildCoverConstellationSvg(themeVariant)
        val refLine = if (referenceNames.isEmpty()) {
            ""
        } else {
            "<p class=\"meta\" style=\"margin-top:8px;\">Grounded in: ${escapeHtml(referenceNames.joinToString(" · "))}</p>"
        }

        val tocListHtml = if (tocEntries.isEmpty()) {
            "<li>Complete Visual Study Notes</li>"
        } else {
            tocEntries.joinToString("\n") { (id, heading, isH1) ->
                val cls = if (isH1) "toc-h1" else "toc-h2"
                "<li class=\"$cls\"><a href=\"#$id\">${escapeHtml(heading)}</a></li>"
            }
        }

        return """
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>${escapeHtml(title)}</title>
<style>
$css
</style>
</head>
<body>
<div class="subj-name">${escapeHtml(subject)}</div>

<!-- COVER PAGE -->
<section class="cover" data-atlas-page-break="after">
  <div class="cover-emblem">$coverSvg</div>
  <div class="tag">${escapeHtml(subject.uppercase())} · VISUAL NOTES ATLAS V2</div>
  <h1>${escapeHtml(title)}</h1>
  <div class="bar"></div>
  <p class="sub">${escapeHtml(subtitle)}</p>
  <p class="meta">${escapeHtml(examLevel)} · ${if (themeVariant == ThemeVariant.DARK_BLUE_PRO) "Dark Blue Pro Theme" else "Ink-Saver Print Theme"}</p>
  $refLine
</section>

<!-- FRONT MATTER: TABLE OF CONTENTS & DIAGRAM COLOUR LEGEND -->
<section class="front-matter" data-atlas-page-break="after">
  <h1 class="nobreak">Contents &amp; Visual Colour Key</h1>
  <div class="box def">
    Every figure in these notes follows the <strong>Visual Notes Atlas V2</strong> system: vector SVG diagrams built for crisp zoom and fast exam reproduction, paired with marks tags, rounded comparison tables, and Exam POV answer skeletons.
  </div>
  <ul class="toc">
    $tocListHtml
  </ul>
  <h3>Universal Diagram Colour Code</h3>
  <table class="legend-table">
    <thead>
      <tr><th style="width:28%;">Colour</th><th>Meaning in Every Diagram</th></tr>
    </thead>
    <tbody>
      <tr><td><span class="swatch" style="background:#6ea2ff"></span>Blue</td><td>Main flow, normal step, primary structure outline</td></tr>
      <tr><td><span class="swatch" style="background:#9fb4ff"></span>Light blue</td><td>Arrows, labels, leader lines, axes</td></tr>
      <tr><td><span class="swatch" style="background:#ffd24d"></span>Gold</td><td>Key result, enzyme, catalyst, checkpoint, remember this</td></tr>
      <tr><td><span class="swatch" style="background:#4fe0bd"></span>Teal</td><td>Product, output, new strand, healthy state</td></tr>
      <tr><td><span class="swatch" style="background:#ff7aa8"></span>Pink</td><td>Alternate pathway, disease, second host, danger</td></tr>
      <tr><td><span class="swatch" style="background:#ffa94d"></span>Orange</td><td>Energy, phosphate, heat, activation</td></tr>
      <tr><td><span class="swatch" style="background:#ff4fd8"></span>Magenta</td><td>Curved electron-pushing arrows (chemistry mechanisms)</td></tr>
    </tbody>
  </table>
</section>

<!-- GENERATED VISUAL NOTES CONTENT -->
<main class="notes-body">
$enrichedBody
</main>

<script>
// Smart A4 Pagination Helper used by AtlasPdfRenderer so figures, tables, boxes, and headings
// never split awkwardly across A4 PDF page boundaries.
window.__atlasPreparePagination = function(pageContentHeightPx) {
  // Reset previous spacers
  document.querySelectorAll('.atlas-pdf-spacer').forEach(function(el) { el.remove(); });
  var rootTop = document.body.getBoundingClientRect().top;

  function insertBreakBefore(el) {
    var rect = el.getBoundingClientRect();
    var topY = rect.top - rootTop;
    var pageIdx = Math.floor(topY / pageContentHeightPx);
    var offsetInPage = topY - (pageIdx * pageContentHeightPx);
    if (offsetInPage > 14) {
      var needed = pageContentHeightPx - offsetInPage;
      var spacer = document.createElement('div');
      spacer.className = 'atlas-pdf-spacer';
      spacer.style.height = Math.ceil(needed) + 'px';
      spacer.style.width = '100%';
      el.parentNode.insertBefore(spacer, el);
    }
  }

  function insertBreakAfter(el) {
    var rect = el.getBoundingClientRect();
    var bottomY = rect.bottom - rootTop;
    var pageIdx = Math.floor((bottomY - 1) / pageContentHeightPx);
    var endOfPage = (pageIdx + 1) * pageContentHeightPx;
    var needed = endOfPage - bottomY;
    if (needed > 4 && needed < pageContentHeightPx - 8) {
      var spacer = document.createElement('div');
      spacer.className = 'atlas-pdf-spacer';
      spacer.style.height = Math.ceil(needed) + 'px';
      spacer.style.width = '100%';
      if (el.nextSibling) {
        el.parentNode.insertBefore(spacer, el.nextSibling);
      } else {
        el.parentNode.appendChild(spacer);
      }
    }
  }

  // 1. Force cover and front-matter onto their own dedicated A4 pages
  document.querySelectorAll('[data-atlas-page-break="after"]').forEach(function(sec) {
    insertBreakAfter(sec);
  });

  // 2. Force new chapters (h1 without .nobreak) onto a clean page top
  var chapters = document.querySelectorAll('main.notes-body h1:not(.nobreak)');
  chapters.forEach(function(h1, idx) {
    if (idx > 0) {
      insertBreakBefore(h1);
    }
  });

  // 3. Keep indivisible visual blocks intact (figures, tables, boxes, h2 headers)
  var blocks = document.querySelectorAll('main.notes-body figure, main.notes-body table, main.notes-body .box, main.notes-body .rxn, main.notes-body h2');
  blocks.forEach(function(block) {
    var rect = block.getBoundingClientRect();
    var h = rect.height;
    // Only push if the element itself fits comfortably on a single page
    if (h > 0 && h < pageContentHeightPx * 0.92) {
      var topY = rect.top - rootTop;
      var bottomY = topY + h;
      var startPage = Math.floor(topY / pageContentHeightPx);
      var endPage = Math.floor((bottomY - 1) / pageContentHeightPx);
      if (endPage > startPage) {
        insertBreakBefore(block);
      }
    }
  });

  var totalHeight = Math.max(document.body.scrollHeight, document.documentElement.scrollHeight);
  var pageCount = Math.max(1, Math.ceil(totalHeight / pageContentHeightPx));
  return JSON.stringify({ totalHeight: totalHeight, pageCount: pageCount });
};
</script>
</body>
</html>
        """.trimIndent()
    }

    private fun extractHeadings(html: String): List<Triple<String, String, Boolean>> {
        val result = mutableListOf<Triple<String, String, Boolean>>()
        val regex = Regex("<(h[12])([^>]*)>(.*?)</\\1>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
        var counter = 1
        regex.findAll(html).forEach { match ->
            val tag = match.groupValues[1].lowercase()
            val inner = match.groupValues[3]
                .replace(Regex("<span[^>]*class=[\"']marks[\"'][^>]*>.*?</span>", RegexOption.IGNORE_CASE), "")
                .replace(Regex("<[^>]+>"), "")
                .replace("&amp;", "&")
                .trim()
            if (inner.isNotBlank()) {
                result.add(Triple("sec-$counter", inner, tag == "h1"))
                counter++
            }
        }
        return result
    }

    private fun injectHeadingIds(html: String): String {
        val regex = Regex("<(h[12])([^>]*)>", RegexOption.IGNORE_CASE)
        var counter = 1
        return regex.replace(html) { match ->
            val tag = match.groupValues[1]
            val attrs = match.groupValues[2]
            val id = "sec-${counter++}"
            if (attrs.contains("id=", ignoreCase = true)) {
                match.value
            } else {
                "<$tag id=\"$id\"$attrs>"
            }
        }
    }

    private fun escapeHtml(text: String): String = text
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")

    private fun buildCoverConstellationSvg(themeVariant: ThemeVariant): String {
        val coreFill = if (themeVariant == ThemeVariant.DARK_BLUE_PRO) "#13203d" else "#eef4ff"
        val coreText = if (themeVariant == ThemeVariant.DARK_BLUE_PRO) "#ffffff" else "#10214a"
        val spokeColor = if (themeVariant == ThemeVariant.DARK_BLUE_PRO) "#2c3b66" else "#b8c7e8"
        return """
        <svg viewBox="0 0 360 190" width="300" height="158" xmlns="http://www.w3.org/2000/svg">
          <g stroke="$spokeColor" stroke-width="1.2">
            <line x1="180" y1="95" x2="180" y2="20"/>
            <line x1="180" y1="95" x2="246" y2="34"/>
            <line x1="180" y1="95" x2="290" y2="76"/>
            <line x1="180" y1="95" x2="282" y2="132"/>
            <line x1="180" y1="95" x2="226" y2="164"/>
            <line x1="180" y1="95" x2="134" y2="164"/>
            <line x1="180" y1="95" x2="78" y2="132"/>
            <line x1="180" y1="95" x2="70" y2="76"/>
            <line x1="180" y1="95" x2="114" y2="34"/>
          </g>
          <circle cx="180" cy="20" r="8" fill="#ffd24d"/>
          <circle cx="246" cy="34" r="9.5" fill="#ff7aa8"/>
          <circle cx="290" cy="76" r="6.5" fill="#4fe0bd"/>
          <circle cx="282" cy="132" r="8" fill="#6ea2ff"/>
          <circle cx="226" cy="164" r="7.5" fill="#ffd24d"/>
          <circle cx="134" cy="164" r="9" fill="#ff7aa8"/>
          <circle cx="78" cy="132" r="7" fill="#4fe0bd"/>
          <circle cx="70" cy="76" r="9.5" fill="#ff7aa8"/>
          <circle cx="114" cy="34" r="7" fill="#4fe0bd"/>
          <circle cx="180" cy="95" r="44" fill="$coreFill" stroke="#4fe0bd" stroke-width="2.2"/>
          <text x="180" y="92" fill="$coreText" font-size="16" font-weight="bold" text-anchor="middle">V2</text>
          <text x="180" y="110" fill="#4fe0bd" font-size="8.5" letter-spacing="2" text-anchor="middle">ATLAS</text>
        </svg>
        """.trimIndent()
    }

    private fun darkBlueProCss(): String = """
        @page {
          size: A4;
          margin: 16mm 14mm 18mm 14mm;
          background: #0b0d12;
          @bottom-center { content: counter(page); color: #6b8cff; font-size: 9pt; font-family: "Inter", "DejaVu Sans", sans-serif; }
          @top-right { content: string(subj); color: #5a6478; font-size: 8pt; font-family: "Inter", "DejaVu Sans", sans-serif; }
        }
        @page cover { @bottom-center { content: none; } @top-right { content: none; } }
        * { box-sizing: border-box; -webkit-print-color-adjust: exact !important; print-color-adjust: exact !important; }
        html, body {
          margin: 0;
          padding: 0;
          background: #0b0d12;
          color: #e8ecf4;
          font-family: "Inter", "DejaVu Sans", "Roboto", sans-serif;
          font-size: 10.3pt;
          line-height: 1.52;
        }
        body { padding: 14px 18px 28px 18px; }
        .subj-name { string-set: subj content(); display: none; }

        /* Cover Page */
        .cover {
          page: cover;
          min-height: 820px;
          display: flex;
          flex-direction: column;
          justify-content: center;
          align-items: center;
          text-align: center;
          padding: 28px 18px;
        }
        .cover-emblem { margin-bottom: 18px; }
        .cover .tag {
          color: #6b8cff;
          letter-spacing: 3.5px;
          font-size: 9.5pt;
          font-weight: 700;
          text-transform: uppercase;
        }
        .cover h1 {
          font-size: 26pt;
          line-height: 1.2;
          color: #ffffff;
          margin: 12px 0 8px;
          border: none;
          page-break-before: auto;
        }
        .cover .sub { color: #9fb4ff; font-size: 12pt; max-width: 580px; margin: 4px auto; }
        .cover .bar {
          width: 150px;
          height: 4px;
          background: linear-gradient(90deg, #3d6bff, #4fe0bd);
          border-radius: 3px;
          margin: 18px auto;
        }
        .cover .meta { color: #8a94a8; font-size: 9pt; margin: 4px 0; }

        /* Headings */
        h1 {
          color: #4f8bff;
          font-size: 19pt;
          border-bottom: 2px solid #3d6bff;
          padding-bottom: 5px;
          margin: 18px 0 10px;
          page-break-before: always;
        }
        h1.nobreak { page-break-before: auto; margin-top: 4px; }
        h2 {
          color: #6ea2ff;
          font-size: 14.5pt;
          margin: 18px 0 8px;
          border-left: 4px solid #3d6bff;
          padding-left: 9px;
          page-break-after: avoid;
          overflow: hidden;
        }
        h3 { color: #9cc0ff; font-size: 11.8pt; margin: 13px 0 5px; page-break-after: avoid; }
        h4 { color: #ffffff; font-size: 10.6pt; margin: 10px 0 4px; page-break-after: avoid; }
        p { margin: 5px 0 7px; }
        strong, b { color: #ffffff; }
        em { color: #cfd8ea; }
        ul, ol { margin: 4px 0 8px 0; padding-left: 20px; }
        li { margin: 3px 0; }
        li::marker { color: #6b8cff; }

        /* Tables */
        table {
          width: 100%;
          border-collapse: separate;
          border-spacing: 0;
          margin: 10px 0 14px;
          border: 1px solid #2c3b66;
          border-radius: 10px;
          overflow: hidden;
          font-size: 9.3pt;
          page-break-inside: avoid;
        }
        th {
          background: #1b3270;
          color: #ffffff;
          text-align: left;
          padding: 7px 9px;
          font-weight: 700;
        }
        td {
          padding: 6px 9px;
          border-top: 1px solid #222c45;
          vertical-align: top;
        }
        tr:nth-child(even) td { background: #121827; }
        tr:nth-child(odd) td { background: #0f1420; }

        /* Atlas Callout Boxes */
        .box {
          border-radius: 10px;
          padding: 10px 13px;
          margin: 9px 0 11px;
          page-break-inside: avoid;
        }
        .def { background: #0f1a33; border: 1px solid #2f5bd6; }
        .def::before { content: "DEFINITION"; display: block; color: #6ea2ff; font-size: 8pt; letter-spacing: 2px; font-weight: 700; margin-bottom: 3px; }
        .formula { background: #101826; border: 1px solid #3d6bff; text-align: center; font-size: 11.2pt; color: #ffffff; }
        .formula::before { content: "FORMULA"; display: block; text-align: left; color: #6ea2ff; font-size: 8pt; letter-spacing: 2px; font-weight: 700; margin-bottom: 3px; }
        .exam { background: #151a10; border: 1px solid #c9a227; }
        .exam::before { content: "EXAM POV"; display: block; color: #ffd24d; font-size: 8pt; letter-spacing: 2px; font-weight: 700; margin-bottom: 3px; }
        .tip { background: #0e1d1a; border: 1px solid #2bb594; }
        .tip::before { content: "MEMORY TRICK"; display: block; color: #4fe0bd; font-size: 8pt; letter-spacing: 2px; font-weight: 700; margin-bottom: 3px; }
        .eg { background: #141426; border: 1px solid #6b5bd6; }
        .eg::before { content: "SOLVED EXAMPLE"; display: block; color: #a99bff; font-size: 8pt; letter-spacing: 2px; font-weight: 700; margin-bottom: 3px; }
        .qbank { background: #12151d; border: 1px dashed #4f8bff; }
        .qbank::before { content: "LIKELY QUESTIONS"; display: block; color: #6ea2ff; font-size: 8pt; letter-spacing: 2px; font-weight: 700; margin-bottom: 3px; }
        .mistake { background: #1d1012; border: 1px solid #ff6b6b; }
        .mistake::before { content: "COMMON MISTAKE"; display: block; color: #ff8a8a; font-size: 8pt; letter-spacing: 2px; font-weight: 700; margin-bottom: 3px; }

        /* Figures & Inline SVGs */
        figure {
          margin: 11px 0 14px;
          text-align: center;
          page-break-inside: avoid;
        }
        figure.panel {
          background: #0f1420;
          border: 1px solid #2c3b66;
          border-radius: 10px;
          padding: 10px;
        }
        figure img, figure svg {
          width: 100%;
          max-width: 100%;
          height: auto;
          display: block;
          margin: 0 auto;
          border-radius: 8px;
        }
        figcaption {
          color: #8fa3cc;
          font-size: 8.8pt;
          margin-top: 6px;
          font-style: italic;
        }
        .rxn {
          background: #0f1420;
          border: 1px solid #2c3b66;
          border-radius: 10px;
          padding: 8px;
          text-align: center;
          page-break-inside: avoid;
          margin: 9px 0;
        }
        .marks {
          float: right;
          color: #ffd24d;
          font-size: 8.5pt;
          font-weight: 700;
          border: 1px solid #c9a227;
          background: #1a180d;
          border-radius: 8px;
          padding: 1px 7px;
          margin-left: 8px;
        }
        .toc { list-style: none; padding-left: 0; margin: 10px 0 16px; }
        .toc li { padding: 3px 0; border-bottom: 1px solid #172033; }
        .toc li.toc-h1 a { color: #6ea2ff; font-weight: 700; text-decoration: none; }
        .toc li.toc-h2 { padding-left: 16px; }
        .toc li.toc-h2 a { color: #cfe0ff; text-decoration: none; font-size: 9.6pt; }
        .swatch {
          display: inline-block;
          width: 10px;
          height: 10px;
          border-radius: 3px;
          margin-right: 7px;
          vertical-align: middle;
        }
        .small { font-size: 8.8pt; color: #9aa6bf; }
        sub, sup { font-size: 72%; }
    """.trimIndent()

    private fun inkSaverLightCss(): String = """
        @page {
          size: A4;
          margin: 16mm 14mm 18mm 14mm;
          background: #ffffff;
        }
        * { box-sizing: border-box; -webkit-print-color-adjust: exact !important; print-color-adjust: exact !important; }
        html, body {
          margin: 0;
          padding: 0;
          background: #ffffff;
          color: #161d2e;
          font-family: "Inter", "DejaVu Sans", "Roboto", sans-serif;
          font-size: 10.3pt;
          line-height: 1.52;
        }
        body { padding: 14px 18px 28px 18px; }
        .subj-name { display: none; }
        .cover {
          min-height: 820px;
          display: flex;
          flex-direction: column;
          justify-content: center;
          align-items: center;
          text-align: center;
          padding: 28px 18px;
        }
        .cover-emblem { margin-bottom: 18px; }
        .cover .tag { color: #2451c7; letter-spacing: 3.5px; font-size: 9.5pt; font-weight: 700; text-transform: uppercase; }
        .cover h1 { font-size: 26pt; color: #0f172a; margin: 12px 0 8px; border: none; }
        .cover .sub { color: #3b4b70; font-size: 12pt; max-width: 580px; }
        .cover .bar { width: 150px; height: 4px; background: linear-gradient(90deg, #2451c7, #149e81); border-radius: 3px; margin: 18px auto; }
        .cover .meta { color: #64748b; font-size: 9pt; }
        h1 { color: #1d4ed8; font-size: 19pt; border-bottom: 2px solid #2563eb; padding-bottom: 5px; margin: 18px 0 10px; page-break-before: always; }
        h1.nobreak { page-break-before: auto; margin-top: 4px; }
        h2 { color: #1e40af; font-size: 14.5pt; margin: 18px 0 8px; border-left: 4px solid #2563eb; padding-left: 9px; page-break-after: avoid; overflow: hidden; }
        h3 { color: #2563eb; font-size: 11.8pt; margin: 13px 0 5px; page-break-after: avoid; }
        h4 { color: #0f172a; font-size: 10.6pt; margin: 10px 0 4px; }
        p { margin: 5px 0 7px; }
        strong, b { color: #0b1120; }
        table { width: 100%; border-collapse: separate; border-spacing: 0; margin: 10px 0 14px; border: 1px solid #cbd5e1; border-radius: 10px; overflow: hidden; font-size: 9.3pt; page-break-inside: avoid; }
        th { background: #1e3a8a; color: #ffffff; text-align: left; padding: 7px 9px; font-weight: 700; }
        td { padding: 6px 9px; border-top: 1px solid #e2e8f0; vertical-align: top; }
        tr:nth-child(even) td { background: #f8fafc; }
        tr:nth-child(odd) td { background: #ffffff; }
        .box { border-radius: 10px; padding: 10px 13px; margin: 9px 0 11px; page-break-inside: avoid; }
        .def { background: #eff6ff; border: 1px solid #3b82f6; }
        .def::before { content: "DEFINITION"; display: block; color: #1d4ed8; font-size: 8pt; letter-spacing: 2px; font-weight: 700; margin-bottom: 3px; }
        .formula { background: #f8fafc; border: 1px solid #2563eb; text-align: center; font-size: 11.2pt; color: #0f172a; }
        .formula::before { content: "FORMULA"; display: block; text-align: left; color: #1d4ed8; font-size: 8pt; letter-spacing: 2px; font-weight: 700; margin-bottom: 3px; }
        .exam { background: #fefce8; border: 1px solid #ca8a04; }
        .exam::before { content: "EXAM POV"; display: block; color: #a16207; font-size: 8pt; letter-spacing: 2px; font-weight: 700; margin-bottom: 3px; }
        .tip { background: #f0fdfa; border: 1px solid #14b8a6; }
        .tip::before { content: "MEMORY TRICK"; display: block; color: #0f766e; font-size: 8pt; letter-spacing: 2px; font-weight: 700; margin-bottom: 3px; }
        .eg { background: #f5f3ff; border: 1px solid #7c3aed; }
        .eg::before { content: "SOLVED EXAMPLE"; display: block; color: #6d28d9; font-size: 8pt; letter-spacing: 2px; font-weight: 700; margin-bottom: 3px; }
        .qbank { background: #f8fafc; border: 1px dashed #2563eb; }
        .qbank::before { content: "LIKELY QUESTIONS"; display: block; color: #1d4ed8; font-size: 8pt; letter-spacing: 2px; font-weight: 700; margin-bottom: 3px; }
        .mistake { background: #fef2f2; border: 1px solid #ef4444; }
        .mistake::before { content: "COMMON MISTAKE"; display: block; color: #b91c1c; font-size: 8pt; letter-spacing: 2px; font-weight: 700; margin-bottom: 3px; }
        figure { margin: 11px 0 14px; text-align: center; page-break-inside: avoid; }
        figure.panel { background: #0f1420; border: 1px solid #334155; border-radius: 10px; padding: 10px; }
        figure img, figure svg { width: 100%; max-width: 100%; height: auto; display: block; margin: 0 auto; border-radius: 8px; }
        figcaption { color: #475569; font-size: 8.8pt; margin-top: 6px; font-style: italic; }
        .marks { float: right; color: #92400e; font-size: 8.5pt; font-weight: 700; border: 1px solid #d97706; background: #fef3c7; border-radius: 8px; padding: 1px 7px; }
        .toc { list-style: none; padding-left: 0; margin: 10px 0 16px; }
        .toc li { padding: 3px 0; border-bottom: 1px solid #e2e8f0; }
        .toc li.toc-h1 a { color: #1d4ed8; font-weight: 700; text-decoration: none; }
        .toc li.toc-h2 { padding-left: 16px; }
        .toc li.toc-h2 a { color: #334155; text-decoration: none; }
        .swatch { display: inline-block; width: 10px; height: 10px; border-radius: 3px; margin-right: 7px; vertical-align: middle; }
        sub, sup { font-size: 72%; }
    """.trimIndent()
}
