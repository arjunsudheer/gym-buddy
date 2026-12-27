package com.arjunsudheer.gymbuddy.workouts.models

/**
 * Built-in catalogs of common workout names grouped by [WorkoutType] to power autocomplete
 * suggestions.
 */
object PopularExercises {
    /** Strength exercises grouped by muscle group. */
    val strength: List<String> = listOf(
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

    /** Backward-compatible alias for the Strength exercise list. */
    val all: List<String> = strength

    /** Cardio activities grouped by modality. */
    val cardio: List<String> = listOf(
        // Running & Walking
        "Outdoor Run",
        "Treadmill Run",
        "Trail Run",
        "Sprint Intervals",
        "Tempo Run",
        "Recovery Jog",
        "Easy Run",
        "Incline Walk",
        "Speed Walk",
        "Outdoor Walk",
        "Rucking",
        // Cycling
        "Outdoor Cycling",
        "Stationary Bike",
        "Spin Class",
        "Assault Bike",
        "Recumbent Bike",
        // Swimming & Water
        "Lap Swimming",
        "Freestyle Swim",
        "Open Water Swim",
        "Water Aerobics",
        // Cardio Machines
        "Elliptical",
        "Stair Climber",
        "Rowing Machine",
        "SkiErg",
        "StepMill",
        "Arc Trainer",
        // HIIT & Conditioning
        "Jump Rope",
        "HIIT",
        "Tabata",
        "Burpees",
        "Mountain Climbers",
        "Battle Ropes",
        "Sled Push",
        "Sled Pull",
        "Jumping Jacks",
        "Box Jumps",
        "Shadowboxing",
        "Heavy Bag",
        "Aerobic Dance",
        "High Knees"
    )

    /** Flexibility and mobility exercises and routines. */
    val flexibilityMobility: List<String> = listOf(
        // Routines
        "Full Body Stretch",
        "Morning Stretch",
        "Post-Workout Cooldown",
        "Bedtime Stretch",
        "Desk Break Stretch",
        "Lower Body Mobility",
        "Upper Body Mobility",
        // Upper Body & Shoulders
        "Chest Opener",
        "Cross-Body Shoulder Stretch",
        "Overhead Tricep Stretch",
        "Doorway Pec Stretch",
        "Thread the Needle",
        "Shoulder Dislocates",
        "Wrist & Forearm Stretch",
        "Lat Stretch",
        // Back & Spine
        "Cat-Cow",
        "Child's Pose",
        "Cobra Stretch",
        "Seated Spinal Twist",
        "Supine Twist",
        "Thoracic Rotation",
        "Neck Rolls",
        "Neck Side Stretch",
        // Hips & Lower Body
        "Hamstring Stretch",
        "Quad Stretch",
        "Pigeon Pose",
        "90/90 Hip Mobility",
        "Hip Flexor Stretch",
        "Butterfly Stretch",
        "Figure Four Stretch",
        "Calf Stretch",
        "Ankle Mobility",
        "IT Band Stretch",
        "Adductor Stretch",
        "Glute Stretch",
        "Standing Forward Fold",
        "Frog Stretch",
        // Dynamic Mobility & Foam Rolling
        "World's Greatest Stretch",
        "Inchworms",
        "Leg Swings",
        "Arm Circles",
        "Hip Circles",
        "Foam Roll Back",
        "Foam Roll Quads",
        "Foam Roll IT Band",
        "Foam Roll Calves"
    )

    /** Mind/body activities including yoga, Pilates, breathwork, and meditation. */
    val mindBody: List<String> = listOf(
        // Yoga Styles & Flows
        "Vinyasa Flow",
        "Hatha Yoga",
        "Ashtanga Yoga",
        "Yin Yoga",
        "Restorative Yoga",
        "Power Yoga",
        "Hot Yoga",
        "Kundalini Yoga",
        "Iyengar Yoga",
        "Chair Yoga",
        "Prenatal Yoga",
        "Yoga Nidra",
        "Sun Salutation A",
        "Sun Salutation B",
        "Morning Flow",
        "Evening Wind-Down",
        "Bedtime Yoga",
        "Recovery Flow",
        "Back Relief Flow",
        "Hip Openers Flow",
        "Balance Flow",
        "Core Yoga",
        // Low-Impact Mind-Body
        "Pilates",
        "Mat Pilates",
        "Reformer Pilates",
        "Barre",
        "Tai Chi",
        "Qigong",
        // Breathwork & Meditation
        "Guided Meditation",
        "Body Scan",
        "Box Breathing",
        "Pranayama",
        "Alternate Nostril Breathing",
        "Breathwork Session",
        "Visualization"
    )

    /** Other sports, outdoor activities, classes, and recovery entries. */
    val other: List<String> = listOf(
        // Team & Racket Sports
        "Basketball",
        "Soccer",
        "Tennis",
        "Pickleball",
        "Volleyball",
        "Badminton",
        "Squash",
        "Flag Football",
        "Ultimate Frisbee",
        // Combat & Martial Arts
        "Boxing",
        "Kickboxing",
        "Muay Thai",
        "Brazilian Jiu-Jitsu",
        "Wrestling",
        // Outdoor & Adventure
        "Hiking",
        "Rock Climbing",
        "Bouldering",
        "Skiing",
        "Snowboarding",
        "Surfing",
        "Skateboarding",
        "Kayaking",
        "Paddleboarding",
        // Classes & Cross-Training
        "Dance",
        "Zumba",
        "CrossFit",
        "Circuit Training",
        // Recovery & Wellness
        "Sauna",
        "Cold Plunge",
        "Steam Room",
        "Massage",
        "Contrast Therapy",
        "Physical Therapy"
    )

    /**
     * Returns the full autocomplete catalog for the given [type].
     */
    fun forType(type: WorkoutType): List<String> = when (type) {
        WorkoutType.STRENGTH -> strength
        WorkoutType.CARDIO -> cardio
        WorkoutType.FLEXIBILITY -> flexibilityMobility
        WorkoutType.MIND_BODY -> mindBody
        WorkoutType.OTHER -> other
        WorkoutType.REST -> emptyList()
    }

    /**
     * Returns up to [maxResults] exercise names matching [query] case-insensitively within [type].
     *
     * Prefix matches are ranked ahead of substring-only matches, with ties broken alphabetically.
     * Returns an empty list if [query] is blank.
     *
     * @param query User-entered search text (leading and trailing whitespace is ignored).
     * @param type Workout category whose catalog should be searched.
     * @param maxResults Maximum number of suggestions to return.
     */
    fun search(
        query: String,
        type: WorkoutType = WorkoutType.STRENGTH,
        maxResults: Int = 5
    ): List<String> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        return forType(type)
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
