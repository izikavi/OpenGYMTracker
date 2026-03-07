package com.bbr.mygymtracker.data.local

import com.bbr.mygymtracker.data.local.entity.ExerciseEntity

data class SeedTemplate(
    val name: String,
    val description: String,
    val exercises: List<SeedTemplateExercise>
)

data class SeedTemplateExercise(
    val exerciseName: String,
    val targetSets: Int,
    val targetReps: Int,
    val restSeconds: Int
)

object SeedData {
    val exercises = listOf(
        // CHEST
        ExerciseEntity(name = "Barbell Bench Press", muscleGroup = "CHEST", equipment = "BARBELL"),
        ExerciseEntity(name = "Incline Barbell Bench Press", muscleGroup = "CHEST", equipment = "BARBELL"),
        ExerciseEntity(name = "Dumbbell Bench Press", muscleGroup = "CHEST", equipment = "DUMBBELL"),
        ExerciseEntity(name = "Incline Dumbbell Press", muscleGroup = "CHEST", equipment = "DUMBBELL"),
        ExerciseEntity(name = "Cable Fly", muscleGroup = "CHEST", equipment = "CABLE"),
        ExerciseEntity(name = "Dumbbell Fly", muscleGroup = "CHEST", equipment = "DUMBBELL"),
        ExerciseEntity(name = "Machine Chest Press", muscleGroup = "CHEST", equipment = "MACHINE"),
        ExerciseEntity(name = "Push-Up", muscleGroup = "CHEST", equipment = "BODYWEIGHT"),
        ExerciseEntity(name = "Dips (Chest)", muscleGroup = "CHEST", equipment = "BODYWEIGHT"),

        // BACK
        ExerciseEntity(name = "Barbell Row", muscleGroup = "BACK", equipment = "BARBELL"),
        ExerciseEntity(name = "Deadlift", muscleGroup = "BACK", equipment = "BARBELL"),
        ExerciseEntity(name = "Pull-Up", muscleGroup = "BACK", equipment = "BODYWEIGHT"),
        ExerciseEntity(name = "Lat Pulldown", muscleGroup = "BACK", equipment = "CABLE"),
        ExerciseEntity(name = "Seated Cable Row", muscleGroup = "BACK", equipment = "CABLE"),
        ExerciseEntity(name = "Dumbbell Row", muscleGroup = "BACK", equipment = "DUMBBELL"),
        ExerciseEntity(name = "T-Bar Row", muscleGroup = "BACK", equipment = "BARBELL"),
        ExerciseEntity(name = "Face Pull", muscleGroup = "BACK", equipment = "CABLE"),

        // SHOULDERS
        ExerciseEntity(name = "Overhead Press", muscleGroup = "SHOULDERS", equipment = "BARBELL"),
        ExerciseEntity(name = "Dumbbell Shoulder Press", muscleGroup = "SHOULDERS", equipment = "DUMBBELL"),
        ExerciseEntity(name = "Lateral Raise", muscleGroup = "SHOULDERS", equipment = "DUMBBELL"),
        ExerciseEntity(name = "Front Raise", muscleGroup = "SHOULDERS", equipment = "DUMBBELL"),
        ExerciseEntity(name = "Reverse Fly", muscleGroup = "SHOULDERS", equipment = "DUMBBELL"),
        ExerciseEntity(name = "Arnold Press", muscleGroup = "SHOULDERS", equipment = "DUMBBELL"),

        // LEGS
        ExerciseEntity(name = "Barbell Squat", muscleGroup = "LEGS", equipment = "BARBELL"),
        ExerciseEntity(name = "Leg Press", muscleGroup = "LEGS", equipment = "MACHINE"),
        ExerciseEntity(name = "Romanian Deadlift", muscleGroup = "LEGS", equipment = "BARBELL"),
        ExerciseEntity(name = "Leg Extension", muscleGroup = "LEGS", equipment = "MACHINE"),
        ExerciseEntity(name = "Leg Curl", muscleGroup = "LEGS", equipment = "MACHINE"),
        ExerciseEntity(name = "Bulgarian Split Squat", muscleGroup = "LEGS", equipment = "DUMBBELL"),
        ExerciseEntity(name = "Calf Raise", muscleGroup = "LEGS", equipment = "MACHINE"),
        ExerciseEntity(name = "Hip Thrust", muscleGroup = "LEGS", equipment = "BARBELL"),
        ExerciseEntity(name = "Goblet Squat", muscleGroup = "LEGS", equipment = "DUMBBELL"),
        ExerciseEntity(name = "Lunges", muscleGroup = "LEGS", equipment = "DUMBBELL"),

        // ARMS
        ExerciseEntity(name = "Barbell Curl", muscleGroup = "ARMS", equipment = "BARBELL"),
        ExerciseEntity(name = "Dumbbell Curl", muscleGroup = "ARMS", equipment = "DUMBBELL"),
        ExerciseEntity(name = "Hammer Curl", muscleGroup = "ARMS", equipment = "DUMBBELL"),
        ExerciseEntity(name = "Tricep Pushdown", muscleGroup = "ARMS", equipment = "CABLE"),
        ExerciseEntity(name = "Skull Crusher", muscleGroup = "ARMS", equipment = "BARBELL"),
        ExerciseEntity(name = "Overhead Tricep Extension", muscleGroup = "ARMS", equipment = "DUMBBELL"),
        ExerciseEntity(name = "Preacher Curl", muscleGroup = "ARMS", equipment = "BARBELL"),

        // CORE
        ExerciseEntity(name = "Plank", muscleGroup = "CORE", equipment = "BODYWEIGHT"),
        ExerciseEntity(name = "Hanging Leg Raise", muscleGroup = "CORE", equipment = "BODYWEIGHT"),
        ExerciseEntity(name = "Cable Crunch", muscleGroup = "CORE", equipment = "CABLE"),
        ExerciseEntity(name = "Ab Wheel Rollout", muscleGroup = "CORE", equipment = "OTHER"),
        ExerciseEntity(name = "Russian Twist", muscleGroup = "CORE", equipment = "BODYWEIGHT"),
    )

    val templates = listOf(
        SeedTemplate(
            name = "Push Day",
            description = "Chest, shoulders, and triceps",
            exercises = listOf(
                SeedTemplateExercise("Barbell Bench Press", 4, 8, 120),
                SeedTemplateExercise("Incline Dumbbell Press", 3, 10, 90),
                SeedTemplateExercise("Overhead Press", 3, 8, 90),
                SeedTemplateExercise("Lateral Raise", 3, 15, 60),
                SeedTemplateExercise("Tricep Pushdown", 3, 12, 60),
                SeedTemplateExercise("Cable Fly", 3, 12, 60),
            )
        ),
        SeedTemplate(
            name = "Pull Day",
            description = "Back, biceps, and rear delts",
            exercises = listOf(
                SeedTemplateExercise("Deadlift", 3, 5, 180),
                SeedTemplateExercise("Barbell Row", 4, 8, 90),
                SeedTemplateExercise("Lat Pulldown", 3, 10, 90),
                SeedTemplateExercise("Seated Cable Row", 3, 10, 90),
                SeedTemplateExercise("Face Pull", 3, 15, 60),
                SeedTemplateExercise("Barbell Curl", 3, 10, 60),
                SeedTemplateExercise("Hammer Curl", 3, 12, 60),
            )
        ),
        SeedTemplate(
            name = "Leg Day",
            description = "Quads, hamstrings, glutes, and calves",
            exercises = listOf(
                SeedTemplateExercise("Barbell Squat", 4, 6, 180),
                SeedTemplateExercise("Romanian Deadlift", 3, 10, 120),
                SeedTemplateExercise("Leg Press", 3, 12, 90),
                SeedTemplateExercise("Leg Extension", 3, 12, 60),
                SeedTemplateExercise("Leg Curl", 3, 12, 60),
                SeedTemplateExercise("Calf Raise", 4, 15, 60),
            )
        ),
        SeedTemplate(
            name = "Upper Body",
            description = "Full upper body workout",
            exercises = listOf(
                SeedTemplateExercise("Barbell Bench Press", 4, 8, 120),
                SeedTemplateExercise("Barbell Row", 4, 8, 90),
                SeedTemplateExercise("Dumbbell Shoulder Press", 3, 10, 90),
                SeedTemplateExercise("Lat Pulldown", 3, 10, 90),
                SeedTemplateExercise("Dumbbell Curl", 3, 12, 60),
                SeedTemplateExercise("Skull Crusher", 3, 12, 60),
            )
        ),
        SeedTemplate(
            name = "Full Body",
            description = "Hit every muscle group in one session",
            exercises = listOf(
                SeedTemplateExercise("Barbell Squat", 3, 8, 120),
                SeedTemplateExercise("Barbell Bench Press", 3, 8, 120),
                SeedTemplateExercise("Barbell Row", 3, 8, 90),
                SeedTemplateExercise("Overhead Press", 3, 10, 90),
                SeedTemplateExercise("Romanian Deadlift", 3, 10, 90),
                SeedTemplateExercise("Hanging Leg Raise", 3, 12, 60),
            )
        ),
    )
}
