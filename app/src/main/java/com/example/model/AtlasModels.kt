package com.example.model

enum class SubjectPreset(
    val displayName: String,
    val shortTag: String,
    val defaultLevel: String,
    val samplePrompt: String,
    val visualRules: String
) {
    CHEMISTRY(
        displayName = "Chemistry",
        shortTag = "CHEM",
        defaultLevel = "BSc 4th Semester · 2M / 5M / 10M Exam Pattern",
        samplePrompt = "Electrochemistry: Daniell Cell, Conductometric Titrations, Kohlrausch Law, and Activation Energy Profile with Catalysis",
        visualRules = """
            CHEMISTRY VISUAL RULES (Atlas V2):
            - Physical chemistry: draw precise SVG graphs with labelled axes, units, and curves; mark end points, Tm, triple points, Ea in gold (#ffd24d). Draw apparatus (Daniell cell, conductivity cell) as labelled schematic SVG with green electron-flow arrows.
            - Solid state & coordination: 3D isometric projections for unit cells (SC/BCC/FCC) and octahedral/tetrahedral complexes; energy-level diagrams for CFT splitting (eg/t2g, Δo/Δt, dashed barycentre); orbital boxes with ↑↓ arrows.
            - Organic chemistry: clean skeletal structural SVG schemes with white bonds, red O (#ff6b6b), blue N (#6ea2ff), reagents above and conditions below reaction arrows, and magenta curved electron-pushing arrows (#ff4fd8); end with a functional-group reaction-map hub.
        """.trimIndent()
    ),
    ZOOLOGY(
        displayName = "Zoology",
        shortTag = "ZOO",
        defaultLevel = "BSc 4th Semester · 2M / 5M / 10M Exam Pattern",
        samplePrompt = "Cell Biology & Immunology: Mitochondria Cut-Away, Fluid Mosaic Membrane, Apoptosis Extrinsic vs Intrinsic Pathways, and IgG Antibody Structure",
        visualRules = """
            ZOOLOGY VISUAL RULES (Atlas V2):
            - Structures: clean schematic labelled SVG diagrams (mitochondria, membrane, antibody Y-structure) with thick coloured strokes and thin grey (#5a6478) leader lines to aligned right-side labels.
            - Processes: cycle wheels (cell cycle arcs with gold checkpoints), stage strips (mitosis/meiosis cells in a row), two-pathway converging flows (extrinsic blue + intrinsic pink -> shared gold executioner box -> teal outcome).
            - Parasitology: two-host life-cycle split panels (intermediate host blue vs definitive host pink) with crossing transfer arrows in gold.
            - Immunology: classification trees, 2x2 matrices (active/passive x natural/artificial), antibody structure, primary vs secondary immune response graphs, and verb-labelled concept maps.
        """.trimIndent()
    ),
    MOLECULAR_BIOLOGY(
        displayName = "Molecular Biology",
        shortTag = "MOL BIO",
        defaultLevel = "BSc 4th Semester · 2M / 5M / 10M Exam Pattern",
        samplePrompt = "DNA Replication Fork, Meselson-Stahl Experiment Panel, Lac Operon ON/OFF State Regulation, and Pre-mRNA Splicing Lariat Mechanism",
        visualRules = """
            MOLECULAR BIOLOGY VISUAL RULES (Atlas V2):
            - Information flow as horizontal pipelines (Central Dogma with transcription/translation arrows and dashed reverse transcription).
            - Enzymes drawn as distinct geometric shapes at their exact real positions (replication fork with helicase, Pol III, SSB, Okazaki fragments, ligase; ribosome A/P/E sites); ALWAYS label 5' and 3' ends clearly.
            - Regulation as ON/OFF twin state gene-bar diagrams (lacI, P, O, lacZ, lacY, lacA with repressor and cAMP-CAP).
            - Experiments as two-tier model + observed result panels (strands on top, CsCl gradient tubes with coloured bands below).
            - DNA denaturation as sigmoid melting curves with Tm marked in gold and hyperchromic shift arrow in teal.
        """.trimIndent()
    ),
    BIOENTREPRENEURSHIP(
        displayName = "Bioentrepreneurship",
        shortTag = "BIOTECH",
        defaultLevel = "BSc 4th Semester · Startup & IP Exam Pattern",
        samplePrompt = "Biotech Startup Blueprint: Funding Stage Pipeline, National vs PCT Patent Filing Routes, SWOT Matrix, TAM-SAM-SOM Nested Circles, and Business Model Canvas",
        visualRules = """
            BIOENTREPRENEURSHIP VISUAL RULES (Atlas V2):
            - Funding & clinical trials as colour-shifted horizontal stage pipelines.
            - Patent filing (National vs PCT) as parallel two-column comparison routes.
            - Strategic frameworks as 2x2 SWOT quadrants, TAM-SAM-SOM nested circles with leader lines, 9-block Business Model Canvas (Value Propositions highlighted gold in centre), and 24-month Gantt roadmap bars with gold milestone markers.
            - Include practical Indian biotech ecosystem schemes (BIRAC, BIG grant, DBTs, Indian Patent Office Form 1/2/9/18) inside tables and Exam POV boxes.
        """.trimIndent()
    ),
    PHYSICS_ENGINEERING(
        displayName = "Physics & Engineering",
        shortTag = "PHYS",
        defaultLevel = "Undergraduate · Derivations & Diagrams Pattern",
        samplePrompt = "Thermodynamics & Waves: Carnot Cycle P-V Diagram, Bragg X-Ray Diffraction Planes, and Energy Band Structure of Semiconductors",
        visualRules = """
            PHYSICS & ENGINEERING VISUAL RULES (Atlas V2):
            - P-V cycles, wave interference, and characteristic curves plotted cleanly as crisp inline SVG coordinate plots with labelled axes, shaded work areas, and key turning points in gold (#ffd24d).
            - Optical/X-ray ray diagrams (Bragg diffraction, refraction, lenses) with colour-coded incident (gold) and reflected/diffracted (teal) rays, angle arcs, and path-difference formula highlighted in gold.
            - Block diagrams and system architectures with clean directional arrows and labelled transfer signals.
        """.trimIndent()
    ),
    COMPUTER_SCIENCE(
        displayName = "Computer Science",
        shortTag = "CS",
        defaultLevel = "BTech / BSc CS · Architecture & Algorithms Pattern",
        samplePrompt = "Operating Systems & DBMS: Process State Transitions, Virtual Memory Paging Architecture, B+ Tree Indexing, and ACID Transaction Lifecycle",
        visualRules = """
            COMPUTER SCIENCE VISUAL RULES (Atlas V2):
            - Architecture and data flow as layered block diagrams, state-transition graphs, sequence diagrams, and memory-layout cross-sections.
            - Complexity comparisons as side-by-side comparison cards + rounded Big-O tables + SVG asymptotic growth curves.
            - Tree/graph data structures drawn with exact SVG nodes, pointers, and step-by-step transformation strips.
        """.trimIndent()
    ),
    GENERAL_ACADEMIC(
        displayName = "General Academic",
        shortTag = "NOTES",
        defaultLevel = "University Exam · 2M / 5M / 10M Pattern",
        samplePrompt = "Climate Systems & Carbon Cycle: Feedback Loops, Atmospheric Layer Cross-Section, Historical Agreements Timeline, and Mitigation vs Adaptation Matrix",
        visualRules = """
            GENERAL ACADEMIC VISUAL RULES (Atlas V2):
            - Automatically apply the Atlas V2 Decision Rules: vertical flowcharts for processes, cycles for repeating systems, trees for classifications, 2x2 matrices or side-by-side cards for comparisons, Venn diagrams for overlaps, timelines for history, and a 6-branch mind map at chapter end.
        """.trimIndent()
    )
}

enum class VisualFamily(val label: String, val accentHex: String) {
    PROCESS("Process & Flow", "#6EA2FF"),
    STRUCTURE("Structures & 3D", "#4FE0BD"),
    HIERARCHY("Hierarchy & Maps", "#FFD24D"),
    COMPARE("Compare & Matrices", "#FF7AA8"),
    DATA("Graphs & Data", "#FFA94D"),
    TIME("Timelines & Gantt", "#B59BFF"),
    NETWORK("Hub & Network", "#6EA2FF"),
    MEMORY("Exam & Memory", "#4FE0BD")
}

data class VisualTypeSpec(
    val id: String,
    val name: String,
    val family: VisualFamily,
    val badge: String,
    val bestFor: String,
    val whyItHelps: String,
    val addOnPrompt: String,
    val previewSvg: String
)

enum class AttachmentKind {
    PDF,
    IMAGE,
    TEXT
}

data class ReferenceAttachment(
    val id: String,
    val uriString: String,
    val displayName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val kind: AttachmentKind,
    val pageCount: Int? = null
)

data class PlanSubtopic(
    val title: String,
    val marksTag: String,
    val visualType: String,
    val figureCaption: String
)

data class PlanChapter(
    val chapterTitle: String,
    val subtopics: List<PlanSubtopic>
)

data class StudyPlan(
    val documentTitle: String,
    val subtitle: String,
    val chapters: List<PlanChapter>
)

enum class ThemeVariant(val label: String, val subtitle: String) {
    DARK_BLUE_PRO("Dark Blue Pro", "Exact Atlas V2 #0B0D12 dark A4 theme"),
    INK_SAVER_LIGHT("Print Light", "Crisp white A4 background for physical ink printing")
}

data class QualityCheckItem(
    val id: String,
    val label: String,
    val detail: String,
    val passed: Boolean
)
