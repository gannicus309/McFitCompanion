package com.ganz.mcfitcompanion.data

data class WorkoutDay(
    val title: String,
    val color: Long,          // ARGB color (e.g., 0xFFFFCDD2)
    val exercises: List<String>
)

object McFitSchedule {
    // Pastel colors (same palette as your images)
    private const val MON = 0xFFFFCDD2
    private const val TUE = 0xFFF8BBD0
    private const val WED = 0xFFE1BEE7
    private const val THU = 0xFFBBDEFB
    private const val FRI = 0xFFC8E6C9
    private const val SAT = 0xFFFFFFC4
    private const val SUN = 0xFFFFE0B2

    val week: LinkedHashMap<String, WorkoutDay> = linkedMapOf(
        "Monday" to WorkoutDay(
            "Monday (Push)", MON, listOf(
                "Rowing warm-up – 5 min",
                "Brustpresse (A01) – 3×12",
                "Butterfly (A02) – 3×12–15",
                "Schulterpresse (C02) – 3×10–12",
                "Trizepsmaschine (D11) – 3×12–15",
                "Reverse Butterfly (~A03) – 3×15",
                "Stairmill – 8–10 min"
            )
        ),
        "Tuesday" to WorkoutDay(
            "Tuesday (Mobility)", TUE, listOf(
                "Cat–Cow, Doorway stretch, Wall angels, Child’s pose",
                "Hamstring stretch, Hip flexor stretch",
                "Thoracic rotations, Band pull-aparts, Neck stretch"
            )
        ),
        "Wednesday" to WorkoutDay(
            "Wednesday (Pull)", WED, listOf(
                "Rowing warm-up – 5 min",
                "Latzugmaschine (B02) – 3×12",
                "Ruderzugmaschine (B01) – 3×12",
                "Überzugmaschine (B21) – 3×12–15",
                "Bizepsmaschine (D01) – 3×12–15",
                "Reverse Butterfly (~A03) – 3×15",
                "Rückenstrecker – 3×15",
                "Stairmill – 8–10 min"
            )
        ),
        "Thursday" to WorkoutDay("Thursday (Mobility)", THU, listOf("Same as Tuesday")),
        "Friday" to WorkoutDay(
            "Friday (Legs + Core)", FRI, listOf(
                "Rowing warm-up – 5 min",
                "Beinpresse (E??) – 3×12",
                "Beinstrecker (E??) – 3×12–15",
                "Beinbeuger (E05) – 3×12–15",
                "Ab-/Adduktor (E??) – 2×15",
                "Calf Raise (E??) – 3×15–20",
                "Bauchmaschine – 3×15–20",
                "Twistermaschine (F23) – 3×15–20",
                "Stairmill – 8–10 min"
            )
        ),
        "Saturday" to WorkoutDay("Saturday (Rest)", SAT, listOf("Light walk 20–30 min or rest")),
        "Sunday" to WorkoutDay("Sunday (Mobility)", SUN, listOf("Same as Tuesday"))
    )
}
