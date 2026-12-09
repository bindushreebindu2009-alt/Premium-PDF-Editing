package com.example.atlas

import com.example.model.VisualFamily
import com.example.model.VisualTypeSpec

data class DiagramColourMeaning(
    val name: String,
    val hex: String,
    val meaning: String
)

object VisualAtlasCatalog {

    val colourLegend = listOf(
        DiagramColourMeaning("Blue", "#6EA2FF", "Main flow, normal step, structure outline"),
        DiagramColourMeaning("Light blue", "#9FB4FF", "Arrows, labels, leader lines"),
        DiagramColourMeaning("Gold", "#FFD24D", "Key result, enzyme, catalyst, remember this"),
        DiagramColourMeaning("Teal", "#4FE0BD", "Product, output, new strand, healthy"),
        DiagramColourMeaning("Pink", "#FF7AA8", "Alternate pathway, disease, second host"),
        DiagramColourMeaning("Orange", "#FFA94D", "Energy, phosphate, heat"),
        DiagramColourMeaning("Violet", "#B59BFF", "Secondary label, light chain, minor feature"),
        DiagramColourMeaning("Magenta", "#FF4FD8", "Curved electron-pushing arrows (chemistry)")
    )

    val visuals: List<VisualTypeSpec> = listOf(
        VisualTypeSpec(
            id = "mind_map",
            name = "Chapter Mind Map",
            family = VisualFamily.HIERARCHY,
            badge = "NEW UPGRADE",
            bestFor = "Start and end of every chapter for 1-minute full revision",
            whyItHelps = "Central circle with 5-6 coloured curved branches and 2-3 leaf keywords each",
            addOnPrompt = "MIND MAP: Chapter mind map, central circle #1b3270 with #6ea2ff stroke, 6 curved branches each in a different Atlas colour, rounded branch boxes, 2-3 short leaf words per branch.",
            previewSvg = """
                <svg viewBox="0 0 340 160" xmlns="http://www.w3.org/2000/svg">
                  <rect width="340" height="160" rx="8" fill="#0f1420"/>
                  <path d="M170,80 Q170,46 170,30" stroke="#6ea2ff" stroke-width="2" fill="none"/>
                  <path d="M170,80 Q225,62 256,48" stroke="#ff7aa8" stroke-width="2" fill="none"/>
                  <path d="M170,80 Q225,100 256,114" stroke="#4fe0bd" stroke-width="2" fill="none"/>
                  <path d="M170,80 Q170,118 170,132" stroke="#ffd24d" stroke-width="2" fill="none"/>
                  <path d="M170,80 Q115,100 84,114" stroke="#b59bff" stroke-width="2" fill="none"/>
                  <path d="M170,80 Q115,62 84,48" stroke="#ffa94d" stroke-width="2" fill="none"/>
                  <circle cx="170" cy="80" r="28" fill="#1b3270" stroke="#6ea2ff" stroke-width="2"/>
                  <text x="170" y="78" fill="#ffffff" font-size="9" font-weight="bold" text-anchor="middle">TOPIC</text>
                  <text x="170" y="90" fill="#9fb4ff" font-size="7" text-anchor="middle">chapter map</text>
                  <rect x="135" y="10" width="70" height="22" rx="6" fill="#13203d" stroke="#6ea2ff" stroke-width="1.3"/>
                  <text x="170" y="24" fill="#e8ecf4" font-size="8.5" text-anchor="middle">Structure</text>
                  <rect x="246" y="34" width="76" height="22" rx="6" fill="#13203d" stroke="#ff7aa8" stroke-width="1.3"/>
                  <text x="284" y="48" fill="#e8ecf4" font-size="8.5" text-anchor="middle">Classes</text>
                  <rect x="246" y="104" width="76" height="22" rx="6" fill="#13203d" stroke="#4fe0bd" stroke-width="1.3"/>
                  <text x="284" y="118" fill="#e8ecf4" font-size="8.5" text-anchor="middle">Functions</text>
                  <rect x="132" y="128" width="76" height="22" rx="6" fill="#13203d" stroke="#ffd24d" stroke-width="1.3"/>
                  <text x="170" y="142" fill="#e8ecf4" font-size="8.5" text-anchor="middle">Mechanism</text>
                  <rect x="18" y="104" width="76" height="22" rx="6" fill="#13203d" stroke="#b59bff" stroke-width="1.3"/>
                  <text x="56" y="118" fill="#e8ecf4" font-size="8.5" text-anchor="middle">Examples</text>
                  <rect x="18" y="34" width="76" height="22" rx="6" fill="#13203d" stroke="#ffa94d" stroke-width="1.3"/>
                  <text x="56" y="48" fill="#e8ecf4" font-size="8.5" text-anchor="middle">Uses</text>
                </svg>
            """.trimIndent()
        ),
        VisualTypeSpec(
            id = "two_pathway",
            name = "Two-Pathway Converging Flow",
            family = VisualFamily.PROCESS,
            badge = "IN NOTES",
            bestFor = "Apoptosis (extrinsic/intrinsic), complement pathways, parallel routes",
            whyItHelps = "Two coloured columns with dashed cross-link merging on one shared gold key box",
            addOnPrompt = "TWO-PATHWAY: Draw two parallel columns (left blue #6ea2ff, right pink #ff7aa8) with column titles, a dashed cross-link arrow where they interact, both converging on one shared gold #ffd24d box, final outcome box in teal #4fe0bd.",
            previewSvg = """
                <svg viewBox="0 0 340 160" xmlns="http://www.w3.org/2000/svg">
                  <rect width="340" height="160" rx="8" fill="#0f1420"/>
                  <text x="88" y="18" fill="#6ea2ff" font-size="8.5" font-weight="bold" text-anchor="middle">PATHWAY A</text>
                  <text x="252" y="18" fill="#ff7aa8" font-size="8.5" font-weight="bold" text-anchor="middle">PATHWAY B</text>
                  <rect x="24" y="26" width="128" height="24" rx="6" fill="#13203d" stroke="#6ea2ff" stroke-width="1.3"/>
                  <text x="88" y="41" fill="#e8ecf4" font-size="8" text-anchor="middle">Trigger / Receptor</text>
                  <rect x="188" y="26" width="128" height="24" rx="6" fill="#13203d" stroke="#ff7aa8" stroke-width="1.3"/>
                  <text x="252" y="41" fill="#e8ecf4" font-size="8" text-anchor="middle">Stress / Alternate</text>
                  <line x1="88" y1="50" x2="88" y2="62" stroke="#9fb4ff" stroke-width="1.4"/>
                  <line x1="252" y1="50" x2="252" y2="62" stroke="#9fb4ff" stroke-width="1.4"/>
                  <rect x="24" y="62" width="128" height="24" rx="6" fill="#13203d" stroke="#6ea2ff" stroke-width="1.3"/>
                  <text x="88" y="77" fill="#e8ecf4" font-size="8" text-anchor="middle">Initiator Step</text>
                  <rect x="188" y="62" width="128" height="24" rx="6" fill="#13203d" stroke="#ff7aa8" stroke-width="1.3"/>
                  <text x="252" y="77" fill="#e8ecf4" font-size="8" text-anchor="middle">Relay Complex</text>
                  <line x1="152" y1="74" x2="188" y2="74" stroke="#9fb4ff" stroke-width="1.2" stroke-dasharray="4,3"/>
                  <line x1="88" y1="86" x2="148" y2="100" stroke="#9fb4ff" stroke-width="1.4"/>
                  <line x1="252" y1="86" x2="192" y2="100" stroke="#9fb4ff" stroke-width="1.4"/>
                  <rect x="92" y="100" width="156" height="22" rx="6" fill="#13203d" stroke="#ffd24d" stroke-width="1.5"/>
                  <text x="170" y="114" fill="#ffd24d" font-size="8.5" font-weight="bold" text-anchor="middle">Shared Key Node</text>
                  <line x1="170" y1="122" x2="170" y2="132" stroke="#4fe0bd" stroke-width="1.4"/>
                  <rect x="64" y="132" width="212" height="22" rx="6" fill="#0e1d1a" stroke="#4fe0bd" stroke-width="1.4"/>
                  <text x="170" y="146" fill="#e8ecf4" font-size="8" text-anchor="middle">Final Converged Outcome</text>
                </svg>
            """.trimIndent()
        ),
        VisualTypeSpec(
            id = "scientific_graph",
            name = "Scientific Graph & Energy Profile",
            family = VisualFamily.DATA,
            badge = "NEW UPGRADE",
            bestFor = "Phase diagrams, kinetics, titrations, immune response, melting curves, Carnot P-V",
            whyItHelps = "Exact curves on dark axes with gold key points (Ea, Km, Tm, triple point, EP)",
            addOnPrompt = "GRAPH: Plot crisp dark-theme SVG scientific graph with #0f1420 background, #9fb4ff labelled axes with units, smooth curves in #6ea2ff and #ff7aa8/#4fe0bd (dashed for catalysed/extrapolated), mark key points (Ea, Km, Tm, EP) in gold #ffd24d directly on plot.",
            previewSvg = """
                <svg viewBox="0 0 340 160" xmlns="http://www.w3.org/2000/svg">
                  <rect width="340" height="160" rx="8" fill="#0f1420"/>
                  <line x1="46" y1="132" x2="314" y2="132" stroke="#9fb4ff" stroke-width="1.4"/>
                  <line x1="46" y1="132" x2="46" y2="20" stroke="#9fb4ff" stroke-width="1.4"/>
                  <path d="M56,108 L108,108 C142,108 156,30 184,30 C212,30 226,120 264,120 L306,120" stroke="#6ea2ff" stroke-width="2.4" fill="none"/>
                  <path d="M56,108 L108,108 C142,108 156,64 184,64 C212,64 226,120 264,120 L306,120" stroke="#4fe0bd" stroke-width="2.2" stroke-dasharray="5,4" fill="none"/>
                  <line x1="184" y1="30" x2="184" y2="108" stroke="#ffd24d" stroke-width="1.4"/>
                  <circle cx="184" cy="30" r="3" fill="#ffd24d"/>
                  <text x="192" y="48" fill="#ffd24d" font-size="8.5" font-weight="bold">Ea (uncat.)</text>
                  <text x="218" y="82" fill="#4fe0bd" font-size="8">Ea (cat.) lower</text>
                  <line x1="286" y1="108" x2="286" y2="120" stroke="#ff7aa8" stroke-width="1.6"/>
                  <text x="256" y="114" fill="#ff7aa8" font-size="8">ΔH &lt; 0</text>
                  <text x="180" y="148" fill="#9fb4ff" font-size="8.5" text-anchor="middle">Reaction coordinate →</text>
                  <text x="18" y="80" fill="#9fb4ff" font-size="8.5" text-anchor="middle" transform="rotate(-90 18 80)">Energy →</text>
                </svg>
            """.trimIndent()
        ),
        VisualTypeSpec(
            id = "reaction_mechanism",
            name = "Organic Curved-Arrow Mechanism",
            family = VisualFamily.PROCESS,
            badge = "IN NOTES",
            bestFor = "Aldol, Cannizzaro, HVZ, Perkin, SN1/SN2 organic mechanisms",
            whyItHelps = "Skeletal structures with reagents over arrows and magenta curved electron-pushing arrows",
            addOnPrompt = "MECHANISM: Draw step-by-step skeletal organic mechanism in inline SVG: white bonds, red O (#ff6b6b), blue N (#6ea2ff), reagents above and conditions below blue reaction arrows, magenta curved electron-pushing arrows (#ff4fd8) from lone pair/bond to target atom.",
            previewSvg = """
                <svg viewBox="0 0 340 160" xmlns="http://www.w3.org/2000/svg">
                  <rect width="340" height="160" rx="8" fill="#0f1420"/>
                  <text x="34" y="88" fill="#ff6b6b" font-size="14" font-weight="bold">HO⁻</text>
                  <text x="88" y="92" fill="#e8ecf4" font-size="13">H</text>
                  <line x1="100" y1="87" x2="122" y2="87" stroke="#ffffff" stroke-width="1.8"/>
                  <line x1="122" y1="87" x2="136" y2="66" stroke="#ffffff" stroke-width="1.8"/>
                  <line x1="136" y1="64" x2="156" y2="64" stroke="#ffffff" stroke-width="1.8"/>
                  <line x1="136" y1="69" x2="156" y2="69" stroke="#ffffff" stroke-width="1.8"/>
                  <text x="160" y="72" fill="#ff6b6b" font-size="14" font-weight="bold">O</text>
                  <path d="M52,72 Q70,54 88,78" stroke="#ff4fd8" stroke-width="1.8" fill="none"/>
                  <polygon points="88,78 81,74 86,69" fill="#ff4fd8"/>
                  <line x1="186" y1="80" x2="246" y2="80" stroke="#6ea2ff" stroke-width="2.2"/>
                  <polygon points="252,80 242,75 242,85" fill="#6ea2ff"/>
                  <text x="218" y="72" fill="#e8ecf4" font-size="8.5" text-anchor="middle">Step 1</text>
                  <text x="218" y="94" fill="#9fb4ff" font-size="7.5" text-anchor="middle">fast, rev.</text>
                  <text x="264" y="72" fill="#ff6b6b" font-size="14" font-weight="bold">O⁻</text>
                  <line x1="286" y1="74" x2="300" y2="88" stroke="#ffffff" stroke-width="1.8"/>
                  <line x1="300" y1="86" x2="322" y2="72" stroke="#ffffff" stroke-width="1.8"/>
                  <line x1="302" y1="90" x2="324" y2="76" stroke="#ffffff" stroke-width="1.8"/>
                  <text x="170" y="136" fill="#ffd24d" font-size="8.5" text-anchor="middle">Enolate Formation · Magenta Curved Arrows</text>
                </svg>
            """.trimIndent()
        ),
        VisualTypeSpec(
            id = "labelled_structure",
            name = "Labelled Organelle / Structure",
            family = VisualFamily.STRUCTURE,
            badge = "IN NOTES",
            bestFor = "Mitochondria, antibody IgG, fluid mosaic membrane, Daniell cell, replication fork",
            whyItHelps = "Clean schematic shapes with grey leader lines to aligned exam labels",
            addOnPrompt = "LABELLED STRUCTURE: Draw clean schematic inline SVG (easy to reproduce in exam in <3 min) with thick coloured strokes (#6ea2ff, #ff7aa8, #4fe0bd), thin grey #5a6478 leader lines pointing to aligned labels on the right, no overlapping text.",
            previewSvg = """
                <svg viewBox="0 0 340 160" xmlns="http://www.w3.org/2000/svg">
                  <rect width="340" height="160" rx="8" fill="#0f1420"/>
                  <ellipse cx="132" cy="82" rx="92" ry="52" fill="#13203d" stroke="#6ea2ff" stroke-width="2.6"/>
                  <path d="M58,82 C58,48 92,42 104,42 L104,76 C104,84 116,84 116,76 L116,42 C132,40 144,42 144,42 L144,78 C144,86 156,86 156,78 L156,42 C178,44 206,54 206,82 C206,110 176,122 156,122 L156,92 C156,84 144,84 144,92 L144,122 C132,123 116,122 116,122 L116,92 C116,84 104,84 104,92 L104,120 C84,116 58,108 58,82 Z" fill="none" stroke="#ff7aa8" stroke-width="2"/>
                  <path d="M122,82 Q132,74 142,82 Q152,90 162,82" stroke="#4fe0bd" stroke-width="2" fill="none"/>
                  <circle cx="84" cy="96" r="2.5" fill="#ffd24d"/>
                  <circle cx="178" cy="70" r="2.5" fill="#ffd24d"/>
                  <line x1="192" y1="44" x2="246" y2="34" stroke="#5a6478" stroke-width="1"/>
                  <text x="250" y="37" fill="#9fb4ff" font-size="8">Outer membrane</text>
                  <line x1="176" y1="58" x2="246" y2="62" stroke="#5a6478" stroke-width="1"/>
                  <text x="250" y="65" fill="#ff7aa8" font-size="8">Cristae (inner)</text>
                  <line x1="162" y1="82" x2="246" y2="92" stroke="#5a6478" stroke-width="1"/>
                  <text x="250" y="95" fill="#4fe0bd" font-size="8">Circular mtDNA</text>
                  <line x1="178" y1="70" x2="246" y2="122" stroke="#5a6478" stroke-width="1"/>
                  <text x="250" y="125" fill="#ffd24d" font-size="8">70S Ribosome</text>
                </svg>
            """.trimIndent()
        ),
        VisualTypeSpec(
            id = "cycle_wheel",
            name = "Cycle Wheel / Ellipse",
            family = VisualFamily.PROCESS,
            badge = "IN NOTES",
            bestFor = "Cell cycle checkpoints, Krebs cycle, translation elongation, nitrogen cycle",
            whyItHelps = "Shows repeating stages and time proportions with gold checkpoint markers",
            addOnPrompt = "CYCLE: Draw cycle diagram with stages arranged around an ellipse or segmented wheel, clockwise arrows between stages, cycle title in gold in the centre, checkpoints/key enzymes highlighted in gold #ffd24d.",
            previewSvg = """
                <svg viewBox="0 0 340 160" xmlns="http://www.w3.org/2000/svg">
                  <rect width="340" height="160" rx="8" fill="#0f1420"/>
                  <path d="M135,80 L135,28 A52,52 0 0,1 174,114 Z" fill="#1b3270" stroke="#0b0d12" stroke-width="1.5"/>
                  <path d="M135,80 L174,114 A52,52 0 0,1 86,96 Z" fill="#1a5c4c" stroke="#0b0d12" stroke-width="1.5"/>
                  <path d="M135,80 L86,96 A52,52 0 0,1 104,38 Z" fill="#5e4a1c" stroke="#0b0d12" stroke-width="1.5"/>
                  <path d="M135,80 L104,38 A52,52 0 0,1 135,28 Z" fill="#6b2b4a" stroke="#0b0d12" stroke-width="1.5"/>
                  <circle cx="135" cy="80" r="20" fill="#0f1420"/>
                  <text x="164" y="74" fill="#ffffff" font-size="9" font-weight="bold">G1</text>
                  <text x="128" y="116" fill="#ffffff" font-size="9" font-weight="bold">S</text>
                  <text x="98" y="74" fill="#ffffff" font-size="9" font-weight="bold">G2</text>
                  <text x="118" y="48" fill="#ffffff" font-size="9" font-weight="bold">M</text>
                  <rect x="170" y="110" width="8" height="8" fill="#ffd24d"/>
                  <rect x="100" y="34" width="8" height="8" fill="#ffd24d"/>
                  <line x1="178" y1="114" x2="224" y2="114" stroke="#5a6478" stroke-width="1"/>
                  <text x="228" y="117" fill="#ffd24d" font-size="8">G1/S Checkpoint</text>
                  <line x1="108" y1="38" x2="224" y2="44" stroke="#5a6478" stroke-width="1"/>
                  <text x="228" y="47" fill="#ffd24d" font-size="8">G2/M Checkpoint</text>
                </svg>
            """.trimIndent()
        ),
        VisualTypeSpec(
            id = "comparison_card",
            name = "Side-by-Side Comparison Card",
            family = VisualFamily.COMPARE,
            badge = "NEW UPGRADE",
            bestFor = "Every 'Differentiate between' question (Mitosis vs Meiosis, DNA vs RNA)",
            whyItHelps = "Paired boxes separated by gold 'vs' badges — faster to revise than plain prose",
            addOnPrompt = "COMPARISON: Draw two coloured headers (left blue #6ea2ff, right pink #ff7aa8), 5-6 paired rows of dark #13203d boxes with a bold gold 'vs' in the centre gap, followed by a rounded HTML table.",
            previewSvg = """
                <svg viewBox="0 0 340 160" xmlns="http://www.w3.org/2000/svg">
                  <rect width="340" height="160" rx="8" fill="#0f1420"/>
                  <rect x="18" y="16" width="136" height="24" rx="6" fill="#13203d" stroke="#6ea2ff" stroke-width="1.5"/>
                  <text x="86" y="32" fill="#ffffff" font-size="9.5" font-weight="bold" text-anchor="middle">MITOSIS</text>
                  <rect x="186" y="16" width="136" height="24" rx="6" fill="#13203d" stroke="#ff7aa8" stroke-width="1.5"/>
                  <text x="254" y="32" fill="#ffffff" font-size="9.5" font-weight="bold" text-anchor="middle">MEIOSIS</text>
                  <rect x="18" y="50" width="136" height="24" rx="6" fill="#121827" stroke="#2c3b66"/>
                  <text x="86" y="65" fill="#e8ecf4" font-size="8.5" text-anchor="middle">Somatic cells</text>
                  <text x="170" y="65" fill="#ffd24d" font-size="8.5" font-weight="bold" text-anchor="middle">vs</text>
                  <rect x="186" y="50" width="136" height="24" rx="6" fill="#121827" stroke="#2c3b66"/>
                  <text x="254" y="65" fill="#e8ecf4" font-size="8.5" text-anchor="middle">Germ cells</text>
                  <rect x="18" y="82" width="136" height="24" rx="6" fill="#121827" stroke="#2c3b66"/>
                  <text x="86" y="97" fill="#e8ecf4" font-size="8.5" text-anchor="middle">2 daughter cells (2n)</text>
                  <text x="170" y="97" fill="#ffd24d" font-size="8.5" font-weight="bold" text-anchor="middle">vs</text>
                  <rect x="186" y="82" width="136" height="24" rx="6" fill="#121827" stroke="#2c3b66"/>
                  <text x="254" y="97" fill="#e8ecf4" font-size="8.5" text-anchor="middle">4 daughter cells (n)</text>
                  <rect x="18" y="114" width="136" height="24" rx="6" fill="#121827" stroke="#2c3b66"/>
                  <text x="86" y="129" fill="#e8ecf4" font-size="8.5" text-anchor="middle">No crossing over</text>
                  <text x="170" y="129" fill="#ffd24d" font-size="8.5" font-weight="bold" text-anchor="middle">vs</text>
                  <rect x="186" y="114" width="136" height="24" rx="6" fill="#121827" stroke="#2c3b66"/>
                  <text x="254" y="129" fill="#e8ecf4" font-size="8.5" text-anchor="middle">Crossing over (Pro I)</text>
                </svg>
            """.trimIndent()
        ),
        VisualTypeSpec(
            id = "matrix_2x2",
            name = "2×2 Matrix / SWOT Quadrant",
            family = VisualFamily.COMPARE,
            badge = "NEW UPGRADE",
            bestFor = "SWOT analysis, Active/Passive × Natural/Artificial immunity, BCG matrix",
            whyItHelps = "Two clear axes dividing four colour-coded quadrants with concrete examples",
            addOnPrompt = "2x2 MATRIX: Draw 4 colour-coded rounded quadrant boxes (teal, blue, pink, orange) with bold gold row and column headers and 2-3 crisp examples inside each box.",
            previewSvg = """
                <svg viewBox="0 0 340 160" xmlns="http://www.w3.org/2000/svg">
                  <rect width="340" height="160" rx="8" fill="#0f1420"/>
                  <text x="116" y="18" fill="#ffd24d" font-size="8" font-weight="bold" text-anchor="middle">HELPFUL</text>
                  <text x="248" y="18" fill="#ffd24d" font-size="8" font-weight="bold" text-anchor="middle">HARMFUL</text>
                  <text x="28" y="60" fill="#ffd24d" font-size="7.5" font-weight="bold" text-anchor="middle">INT</text>
                  <text x="28" y="122" fill="#ffd24d" font-size="7.5" font-weight="bold" text-anchor="middle">EXT</text>
                  <rect x="52" y="26" width="128" height="56" rx="8" fill="#0e1d1a" stroke="#4fe0bd" stroke-width="1.4"/>
                  <text x="116" y="46" fill="#4fe0bd" font-size="9" font-weight="bold" text-anchor="middle">Strengths</text>
                  <text x="116" y="62" fill="#e8ecf4" font-size="7.5" text-anchor="middle">Patented tech · R&amp;D</text>
                  <rect x="188" y="26" width="128" height="56" rx="8" fill="#1d1012" stroke="#ff7aa8" stroke-width="1.4"/>
                  <text x="252" y="46" fill="#ff7aa8" font-size="9" font-weight="bold" text-anchor="middle">Weaknesses</text>
                  <text x="252" y="62" fill="#e8ecf4" font-size="7.5" text-anchor="middle">Capital · Distribution</text>
                  <rect x="52" y="90" width="128" height="56" rx="8" fill="#0f1a33" stroke="#6ea2ff" stroke-width="1.4"/>
                  <text x="116" y="110" fill="#6ea2ff" font-size="9" font-weight="bold" text-anchor="middle">Opportunities</text>
                  <text x="116" y="126" fill="#e8ecf4" font-size="7.5" text-anchor="middle">BIRAC grants · Demand</text>
                  <rect x="188" y="90" width="128" height="56" rx="8" fill="#1b150e" stroke="#ffa94d" stroke-width="1.4"/>
                  <text x="252" y="110" fill="#ffa94d" font-size="9" font-weight="bold" text-anchor="middle">Threats</text>
                  <text x="252" y="126" fill="#e8ecf4" font-size="7.5" text-anchor="middle">Competitors · Policy</text>
                </svg>
            """.trimIndent()
        ),
        VisualTypeSpec(
            id = "venn_diagram",
            name = "2-Circle Venn Diagram",
            family = VisualFamily.COMPARE,
            badge = "IN NOTES",
            bestFor = "Similarities and differences (DNA vs RNA, Prokaryote vs Eukaryote)",
            whyItHelps = "Translucent overlapping circles show unique vs shared attributes at a glance",
            addOnPrompt = "VENN: Draw 2 overlapping circles (#6ea2ff and #ff7aa8 with fill-opacity 0.22), unique points on left and right, shared features centred inside the overlap with gold heading.",
            previewSvg = """
                <svg viewBox="0 0 340 160" xmlns="http://www.w3.org/2000/svg">
                  <rect width="340" height="160" rx="8" fill="#0f1420"/>
                  <circle cx="136" cy="80" r="56" fill="#6ea2ff" fill-opacity="0.22" stroke="#6ea2ff" stroke-width="1.8"/>
                  <circle cx="204" cy="80" r="56" fill="#ff7aa8" fill-opacity="0.22" stroke="#ff7aa8" stroke-width="1.8"/>
                  <text x="110" y="64" fill="#6ea2ff" font-size="9" font-weight="bold" text-anchor="middle">DNA only</text>
                  <text x="110" y="80" fill="#e8ecf4" font-size="7.5" text-anchor="middle">deoxyribose</text>
                  <text x="110" y="93" fill="#e8ecf4" font-size="7.5" text-anchor="middle">thymine</text>
                  <text x="170" y="66" fill="#ffd24d" font-size="9" font-weight="bold" text-anchor="middle">Both</text>
                  <text x="170" y="81" fill="#ffffff" font-size="7.5" text-anchor="middle">A, G, C</text>
                  <text x="170" y="94" fill="#ffffff" font-size="7.5" text-anchor="middle">5'→3'</text>
                  <text x="230" y="64" fill="#ff7aa8" font-size="9" font-weight="bold" text-anchor="middle">RNA only</text>
                  <text x="230" y="80" fill="#e8ecf4" font-size="7.5" text-anchor="middle">ribose</text>
                  <text x="230" y="93" fill="#e8ecf4" font-size="7.5" text-anchor="middle">uracil</text>
                </svg>
            """.trimIndent()
        ),
        VisualTypeSpec(
            id = "timeline_strip",
            name = "Discovery Timeline",
            family = VisualFamily.TIME,
            badge = "NEW UPGRADE",
            bestFor = "History of discoveries, landmark experiments, scientists & years",
            whyItHelps = "Years in gold alternating above and below a blue timeline bar stick in memory",
            addOnPrompt = "TIMELINE: Horizontal #6ea2ff line with gold #ffd24d milestone dots, bold gold years and crisp white event captions alternating above and below the line.",
            previewSvg = """
                <svg viewBox="0 0 340 160" xmlns="http://www.w3.org/2000/svg">
                  <rect width="340" height="160" rx="8" fill="#0f1420"/>
                  <line x1="34" y1="80" x2="306" y2="80" stroke="#6ea2ff" stroke-width="2.4"/>
                  <circle cx="56" cy="80" r="6" fill="#ffd24d"/>
                  <text x="56" y="56" fill="#ffd24d" font-size="9" font-weight="bold" text-anchor="middle">1858</text>
                  <text x="56" y="42" fill="#e8ecf4" font-size="7.5" text-anchor="middle">Virchow</text>
                  <circle cx="132" cy="80" r="6" fill="#ffd24d"/>
                  <text x="132" y="106" fill="#ffd24d" font-size="9" font-weight="bold" text-anchor="middle">1953</text>
                  <text x="132" y="120" fill="#e8ecf4" font-size="7.5" text-anchor="middle">Double Helix</text>
                  <circle cx="208" cy="80" r="6" fill="#ffd24d"/>
                  <text x="208" y="56" fill="#ffd24d" font-size="9" font-weight="bold" text-anchor="middle">1958</text>
                  <text x="208" y="42" fill="#e8ecf4" font-size="7.5" text-anchor="middle">Meselson-Stahl</text>
                  <circle cx="284" cy="80" r="6" fill="#ffd24d"/>
                  <text x="284" y="106" fill="#ffd24d" font-size="9" font-weight="bold" text-anchor="middle">1972</text>
                  <text x="284" y="120" fill="#e8ecf4" font-size="7.5" text-anchor="middle">Fluid Mosaic</text>
                </svg>
            """.trimIndent()
        ),
        VisualTypeSpec(
            id = "answer_skeleton",
            name = "10-Mark Answer Skeleton Strip",
            family = VisualFamily.MEMORY,
            badge = "NEW UPGRADE",
            bestFor = "Every 10-mark exam answer layout and mark distribution",
            whyItHelps = "Proportional blocks show exact exam allocation: Intro → Diagram → Points → Types → Conclusion",
            addOnPrompt = "ANSWER SKELETON: Draw proportional coloured horizontal blocks showing a 10M answer split (Intro ~1M, Labelled Diagram ~3M in gold, Keyword Points ~3M in teal, Types/Table ~2M in violet, Conclusion ~1M in pink).",
            previewSvg = """
                <svg viewBox="0 0 340 160" xmlns="http://www.w3.org/2000/svg">
                  <rect width="340" height="160" rx="8" fill="#0f1420"/>
                  <rect x="14" y="44" width="44" height="58" rx="6" fill="#13203d" stroke="#6ea2ff" stroke-width="1.4"/>
                  <text x="36" y="68" fill="#6ea2ff" font-size="8" font-weight="bold" text-anchor="middle">Intro</text>
                  <text x="36" y="118" fill="#ffd24d" font-size="7.5" text-anchor="middle">~1M</text>
                  <rect x="64" y="44" width="84" height="58" rx="6" fill="#151a10" stroke="#ffd24d" stroke-width="1.5"/>
                  <text x="106" y="68" fill="#ffd24d" font-size="8.5" font-weight="bold" text-anchor="middle">Diagram</text>
                  <text x="106" y="84" fill="#e8ecf4" font-size="7" text-anchor="middle">neat labelled</text>
                  <text x="106" y="118" fill="#ffd24d" font-size="7.5" text-anchor="middle">~3M</text>
                  <rect x="154" y="44" width="82" height="58" rx="6" fill="#0e1d1a" stroke="#4fe0bd" stroke-width="1.4"/>
                  <text x="195" y="68" fill="#4fe0bd" font-size="8.5" font-weight="bold" text-anchor="middle">Points</text>
                  <text x="195" y="84" fill="#e8ecf4" font-size="7" text-anchor="middle">8-10 keywords</text>
                  <text x="195" y="118" fill="#ffd24d" font-size="7.5" text-anchor="middle">~3M</text>
                  <rect x="242" y="44" width="46" height="58" rx="6" fill="#141426" stroke="#b59bff" stroke-width="1.4"/>
                  <text x="265" y="68" fill="#b59bff" font-size="8" font-weight="bold" text-anchor="middle">Types</text>
                  <text x="265" y="118" fill="#ffd24d" font-size="7.5" text-anchor="middle">~2M</text>
                  <rect x="294" y="44" width="34" height="58" rx="6" fill="#1d1012" stroke="#ff7aa8" stroke-width="1.4"/>
                  <text x="311" y="68" fill="#ff7aa8" font-size="7.5" font-weight="bold" text-anchor="middle">End</text>
                  <text x="311" y="118" fill="#ffd24d" font-size="7.5" text-anchor="middle">~1M</text>
                </svg>
            """.trimIndent()
        ),
        VisualTypeSpec(
            id = "reaction_hub",
            name = "Hub-and-Spoke Reaction / Ecosystem Map",
            family = VisualFamily.NETWORK,
            badge = "NEW UPGRADE",
            bestFor = "Functional-group reactions, startup ecosystem, factors affecting a process",
            whyItHelps = "Central gold-bordered oval connected via labelled reagent arrows to all product boxes",
            addOnPrompt = "HUB-AND-SPOKE: Central oval in #1b3270 with gold #ffd24d border, 6 radial arrows labelled with reagents/factors leading to colour-coded rounded outcome boxes.",
            previewSvg = """
                <svg viewBox="0 0 340 160" xmlns="http://www.w3.org/2000/svg">
                  <rect width="340" height="160" rx="8" fill="#0f1420"/>
                  <ellipse cx="170" cy="80" rx="44" ry="22" fill="#1b3270" stroke="#ffd24d" stroke-width="1.8"/>
                  <text x="170" y="83" fill="#ffffff" font-size="9.5" font-weight="bold" text-anchor="middle">CH₃CHO</text>
                  <line x1="170" y1="58" x2="170" y2="34" stroke="#6ea2ff" stroke-width="1.5"/>
                  <rect x="128" y="12" width="84" height="20" rx="5" fill="#13203d" stroke="#6ea2ff"/>
                  <text x="170" y="25" fill="#e8ecf4" font-size="7.5" text-anchor="middle">Cyanohydrin</text>
                  <line x1="208" y1="68" x2="254" y2="48" stroke="#4fe0bd" stroke-width="1.5"/>
                  <rect x="248" y="30" width="76" height="20" rx="5" fill="#13203d" stroke="#4fe0bd"/>
                  <text x="286" y="43" fill="#e8ecf4" font-size="7.5" text-anchor="middle">1° Alcohol</text>
                  <line x1="208" y1="92" x2="254" y2="114" stroke="#ff7aa8" stroke-width="1.5"/>
                  <rect x="248" y="110" width="76" height="20" rx="5" fill="#13203d" stroke="#ff7aa8"/>
                  <text x="286" y="123" fill="#e8ecf4" font-size="7.5" text-anchor="middle">Aldol Product</text>
                  <line x1="132" y1="68" x2="86" y2="48" stroke="#b59bff" stroke-width="1.5"/>
                  <rect x="16" y="30" width="76" height="20" rx="5" fill="#13203d" stroke="#b59bff"/>
                  <text x="54" y="43" fill="#e8ecf4" font-size="7.5" text-anchor="middle">2,4-DNP</text>
                  <line x1="132" y1="92" x2="86" y2="114" stroke="#ffa94d" stroke-width="1.5"/>
                  <rect x="16" y="110" width="76" height="20" rx="5" fill="#13203d" stroke="#ffa94d"/>
                  <text x="54" y="123" fill="#e8ecf4" font-size="7.5" text-anchor="middle">Clemmensen</text>
                </svg>
            """.trimIndent()
        ),
        VisualTypeSpec(
            id = "nested_circles",
            name = "Nested Circles (TAM-SAM-SOM)",
            family = VisualFamily.HIERARCHY,
            badge = "NEW UPGRADE",
            bestFor = "Market sizing (TAM-SAM-SOM), levels of biological organisation",
            whyItHelps = "Concentric offset circles visually prove part-of-a-whole hierarchy",
            addOnPrompt = "NESTED CIRCLES: Draw 3 offset nested circles (outer blue #6ea2ff, middle teal #4fe0bd, inner gold #ffd24d) with thin grey leader lines to concise one-line meanings on the right.",
            previewSvg = """
                <svg viewBox="0 0 340 160" xmlns="http://www.w3.org/2000/svg">
                  <rect width="340" height="160" rx="8" fill="#0f1420"/>
                  <circle cx="110" cy="82" r="56" fill="#6ea2ff" fill-opacity="0.14" stroke="#6ea2ff" stroke-width="1.6"/>
                  <circle cx="110" cy="100" r="38" fill="#4fe0bd" fill-opacity="0.16" stroke="#4fe0bd" stroke-width="1.6"/>
                  <circle cx="110" cy="118" r="20" fill="#ffd24d" fill-opacity="0.18" stroke="#ffd24d" stroke-width="1.6"/>
                  <text x="110" y="44" fill="#6ea2ff" font-size="9" font-weight="bold" text-anchor="middle">TAM</text>
                  <text x="110" y="78" fill="#4fe0bd" font-size="9" font-weight="bold" text-anchor="middle">SAM</text>
                  <text x="110" y="121" fill="#ffd24d" font-size="8.5" font-weight="bold" text-anchor="middle">SOM</text>
                  <line x1="158" y1="54" x2="200" y2="46" stroke="#5a6478"/>
                  <text x="206" y="49" fill="#9fb4ff" font-size="8">Total Addressable Market</text>
                  <line x1="146" y1="88" x2="200" y2="86" stroke="#5a6478"/>
                  <text x="206" y="89" fill="#4fe0bd" font-size="8">Serviceable Market</text>
                  <line x1="130" y1="118" x2="200" y2="122" stroke="#5a6478"/>
                  <text x="206" y="125" fill="#ffd24d" font-size="8">Obtainable Share (3-5 yr)</text>
                </svg>
            """.trimIndent()
        ),
        VisualTypeSpec(
            id = "gantt_roadmap",
            name = "Gantt / Project Roadmap",
            family = VisualFamily.TIME,
            badge = "NEW UPGRADE",
            bestFor = "Startup plans, clinical trial phases, 24-month R&D milestones",
            whyItHelps = "Overlapping colour-coded timeline bars with gold milestone diamonds",
            addOnPrompt = "GANTT ROADMAP: Draw horizontal rounded bars in Atlas colours on a month column grid (M1..M24) with left-aligned task names and a gold triangle milestone marker.",
            previewSvg = """
                <svg viewBox="0 0 340 160" xmlns="http://www.w3.org/2000/svg">
                  <rect width="340" height="160" rx="8" fill="#0f1420"/>
                  <text x="128" y="20" fill="#9fb4ff" font-size="7.5">M1</text>
                  <text x="184" y="20" fill="#9fb4ff" font-size="7.5">M6</text>
                  <text x="240" y="20" fill="#9fb4ff" font-size="7.5">M12</text>
                  <text x="296" y="20" fill="#9fb4ff" font-size="7.5">M24</text>
                  <line x1="134" y1="26" x2="134" y2="142" stroke="#1e2942"/>
                  <line x1="190" y1="26" x2="190" y2="142" stroke="#1e2942"/>
                  <line x1="246" y1="26" x2="246" y2="142" stroke="#1e2942"/>
                  <text x="116" y="45" fill="#e8ecf4" font-size="8" text-anchor="end">Research</text>
                  <rect x="126" y="34" width="60" height="14" rx="7" fill="#6ea2ff"/>
                  <text x="116" y="69" fill="#e8ecf4" font-size="8" text-anchor="end">Proof of Lab</text>
                  <rect x="158" y="58" width="76" height="14" rx="7" fill="#4fe0bd"/>
                  <text x="116" y="93" fill="#e8ecf4" font-size="8" text-anchor="end">Patent Filing</text>
                  <rect x="196" y="82" width="58" height="14" rx="7" fill="#ffd24d"/>
                  <text x="116" y="117" fill="#e8ecf4" font-size="8" text-anchor="end">Pilot Launch</text>
                  <rect x="248" y="106" width="66" height="14" rx="7" fill="#ff7aa8"/>
                  <polygon points="224,132 230,142 218,142" fill="#ffd24d"/>
                  <text x="236" y="141" fill="#ffd24d" font-size="7.5">Milestone</text>
                </svg>
            """.trimIndent()
        )
    )
}
