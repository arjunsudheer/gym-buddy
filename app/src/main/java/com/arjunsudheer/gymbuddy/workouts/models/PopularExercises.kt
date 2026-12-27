package com.arjunsudheer.gymbuddy.workouts.models

/**
 * Built-in catalog of common exercises used to power name autocomplete suggestions.
 */
object PopularExercises {
    /** Full list of curated exercise names grouped by muscle group. */
    val all: List<String> = listOf(
        // Chest
        "Bench Press",
        "Incline Bench Press",
        "Decline Bench Press",
        "Dumbbell Bench Press",
        "Incline Dumbbell Press",
        "Dumbbell Flyes",
        "Cable Crossover",
        "Chest Press Machine",
        "Pec Deck",
        "Push-Up",
        "Chest Dip",
        // Back
        "Deadlift",
        "Barbell Row",
        "Dumbbell Row",
        "Pendlay Row",
        "T-Bar Row",
        "Seated Cable Row",
        "Lat Pulldown",
        "Pull-Up",
        "Chin-Up",
        "Face Pull",
        "Rack Pull",
        "Straight-Arm Pulldown",
        // Shoulders
        "Overhead Press",
        "Dumbbell Shoulder Press",
        "Arnold Press",
        "Lateral Raise",
        "Front Raise",
        "Rear Delt Fly",
        "Shrugs",
        "Upright Row",
        // Legs
        "Barbell Squat",
        "Front Squat",
        "Goblet Squat",
        "Hack Squat",
        "Leg Press",
        "Romanian Deadlift",
        "Sumo Deadlift",
        "Lunges",
        "Bulgarian Split Squat",
        "Leg Extension",
        "Leg Curl",
        "Hip Thrust",
        "Calf Raise",
        // Arms
        "Bicep Curl",
        "Hammer Curl",
        "Preacher Curl",
        "Concentration Curl",
        "Cable Curl",
        "Tricep Pushdown",
        "Overhead Tricep Extension",
        "Skull Crusher",
        "Close-Grip Bench Press",
        "Tricep Dip",
        "Wrist Curl",
        // Core
        "Cable Crunch",
        "Hanging Leg Raise",
        "Russian Twist",
        "Ab Wheel Rollout",
        "Plank"
    )

    /**
     * Returns up to [maxResults] exercise names matching [query] case-insensitively.
     *
     * Prefix matches are ranked ahead of substring-only matches, with ties broken alphabetically.
     * Returns an empty list if [query] is blank.
     *
     * @param query User-entered search text (leading and trailing whitespace is ignored).
     * @param maxResults Maximum number of suggestions to return.
     */
    fun search(query: String, maxResults: Int = 5): List<String> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        return all
            .filter { it.contains(trimmed, ignoreCase = true) }
            .sortedWith(
                // false < true, so prefix matches sort before substring-only matches.
                compareBy<String> {
                    !it.startsWith(trimmed, ignoreCase = true)
                }.thenBy { it }
            )
            .take(maxResults)
    }
}
