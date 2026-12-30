package com.example.data.local

import com.example.data.local.entity.ExerciseEntity
import com.example.data.local.entity.FoodItemEntity

object SeedData {

    val defaultFoods: List<FoodItemEntity> = listOf(
        // Proteins
        FoodItemEntity(name = "Grilled Chicken Breast", category = "Protein", servingLabel = "150g", calories = 248, proteinG = 46.5, carbsG = 0.0, fatsG = 5.4),
        FoodItemEntity(name = "Salmon Fillet", category = "Protein", servingLabel = "150g", calories = 312, proteinG = 33.0, carbsG = 0.0, fatsG = 19.5),
        FoodItemEntity(name = "Whole Eggs", category = "Protein", servingLabel = "2 large", calories = 143, proteinG = 12.6, carbsG = 0.7, fatsG = 9.5),
        FoodItemEntity(name = "Egg Whites", category = "Protein", servingLabel = "1 cup", calories = 126, proteinG = 26.5, carbsG = 1.8, fatsG = 0.4),
        FoodItemEntity(name = "Greek Yogurt (0%)", category = "Protein", servingLabel = "170g", calories = 100, proteinG = 17.0, carbsG = 6.0, fatsG = 0.0),
        FoodItemEntity(name = "Whey Protein Shake", category = "Protein", servingLabel = "1 scoop", calories = 120, proteinG = 24.0, carbsG = 3.0, fatsG = 1.5),
        FoodItemEntity(name = "Lean Turkey Breast", category = "Protein", servingLabel = "120g", calories = 162, proteinG = 35.0, carbsG = 0.0, fatsG = 1.8),
        FoodItemEntity(name = "Firm Tofu", category = "Protein", servingLabel = "150g", calories = 144, proteinG = 17.0, carbsG = 3.5, fatsG = 8.0),
        FoodItemEntity(name = "Cottage Cheese", category = "Protein", servingLabel = "1 cup", calories = 183, proteinG = 25.0, carbsG = 7.6, fatsG = 5.1),
        FoodItemEntity(name = "Tuna in Water", category = "Protein", servingLabel = "1 can", calories = 128, proteinG = 28.0, carbsG = 0.0, fatsG = 1.0),
        FoodItemEntity(name = "Paneer (Low Fat)", category = "Protein", servingLabel = "100g", calories = 185, proteinG = 18.0, carbsG = 4.0, fatsG = 11.0),

        // Carbs & Grains
        FoodItemEntity(name = "Rolled Oats", category = "Carbs", servingLabel = "1/2 cup dry", calories = 150, proteinG = 5.0, carbsG = 27.0, fatsG = 2.5),
        FoodItemEntity(name = "Cooked Brown Rice", category = "Carbs", servingLabel = "1 cup", calories = 216, proteinG = 5.0, carbsG = 45.0, fatsG = 1.8),
        FoodItemEntity(name = "Cooked White Rice", category = "Carbs", servingLabel = "1 cup", calories = 205, proteinG = 4.3, carbsG = 44.5, fatsG = 0.4),
        FoodItemEntity(name = "Cooked Quinoa", category = "Carbs", servingLabel = "1 cup", calories = 222, proteinG = 8.1, carbsG = 39.4, fatsG = 3.6),
        FoodItemEntity(name = "Sweet Potato", category = "Carbs", servingLabel = "1 medium", calories = 112, proteinG = 2.0, carbsG = 26.0, fatsG = 0.1),
        FoodItemEntity(name = "Whole Wheat Toast", category = "Carbs", servingLabel = "2 slices", calories = 160, proteinG = 7.0, carbsG = 28.0, fatsG = 2.2),
        FoodItemEntity(name = "Banana", category = "Carbs", servingLabel = "1 medium", calories = 105, proteinG = 1.3, carbsG = 27.0, fatsG = 0.4),
        FoodItemEntity(name = "Cooked Lentils (Dal)", category = "Carbs", servingLabel = "1 cup", calories = 230, proteinG = 18.0, carbsG = 40.0, fatsG = 0.8),
        FoodItemEntity(name = "Black Beans", category = "Carbs", servingLabel = "1 cup", calories = 227, proteinG = 15.2, carbsG = 40.8, fatsG = 0.9),
        FoodItemEntity(name = "Whole Wheat Pasta", category = "Carbs", servingLabel = "1 cup cooked", calories = 174, proteinG = 7.5, carbsG = 37.2, fatsG = 0.8),

        // Healthy Fats
        FoodItemEntity(name = "Avocado", category = "Fats", servingLabel = "1/2 fruit", calories = 120, proteinG = 1.5, carbsG = 6.4, fatsG = 11.0),
        FoodItemEntity(name = "Almonds", category = "Fats", servingLabel = "28g handful", calories = 164, proteinG = 6.0, carbsG = 6.1, fatsG = 14.2),
        FoodItemEntity(name = "Peanut Butter", category = "Fats", servingLabel = "1 tbsp", calories = 94, proteinG = 4.0, carbsG = 3.1, fatsG = 8.0),
        FoodItemEntity(name = "Olive Oil", category = "Fats", servingLabel = "1 tbsp", calories = 119, proteinG = 0.0, carbsG = 0.0, fatsG = 13.5),
        FoodItemEntity(name = "Chia Seeds", category = "Fats", servingLabel = "1 tbsp", calories = 58, proteinG = 2.0, carbsG = 5.1, fatsG = 3.7),
        FoodItemEntity(name = "Walnuts", category = "Fats", servingLabel = "28g handful", calories = 185, proteinG = 4.3, carbsG = 3.9, fatsG = 18.5),

        // Fruits & Veggies
        FoodItemEntity(name = "Blueberries", category = "Produce", servingLabel = "1 cup", calories = 84, proteinG = 1.1, carbsG = 21.4, fatsG = 0.5),
        FoodItemEntity(name = "Apple", category = "Produce", servingLabel = "1 medium", calories = 95, proteinG = 0.5, carbsG = 25.0, fatsG = 0.3),
        FoodItemEntity(name = "Steamed Broccoli", category = "Produce", servingLabel = "1 cup", calories = 55, proteinG = 3.7, carbsG = 11.2, fatsG = 0.6),
        FoodItemEntity(name = "Baby Spinach", category = "Produce", servingLabel = "2 cups", calories = 14, proteinG = 1.7, carbsG = 2.2, fatsG = 0.2),
        FoodItemEntity(name = "Edamame Beans", category = "Produce", servingLabel = "1 cup shelled", calories = 188, proteinG = 18.5, carbsG = 13.8, fatsG = 8.1),

        // Meals & Snacks
        FoodItemEntity(name = "Chicken Quinoa Bowl", category = "Meals", servingLabel = "1 bowl", calories = 520, proteinG = 44.0, carbsG = 46.0, fatsG = 17.0),
        FoodItemEntity(name = "Berry Protein Smoothie", category = "Meals", servingLabel = "1 glass", calories = 290, proteinG = 28.0, carbsG = 34.0, fatsG = 4.5),
        FoodItemEntity(name = "Avocado Egg Toast", category = "Meals", servingLabel = "2 slices", calories = 390, proteinG = 18.0, carbsG = 32.0, fatsG = 21.0),
        FoodItemEntity(name = "Dark Chocolate (85%)", category = "Snacks", servingLabel = "25g", calories = 148, proteinG = 2.2, carbsG = 7.5, fatsG = 12.2),
        FoodItemEntity(name = "Rice Cakes & Honey", category = "Snacks", servingLabel = "2 cakes", calories = 110, proteinG = 1.5, carbsG = 24.0, fatsG = 0.5),
        FoodItemEntity(name = "Trail Mix", category = "Snacks", servingLabel = "40g", calories = 188, proteinG = 5.5, carbsG = 18.0, fatsG = 11.5)
    )

    val defaultExercises: List<ExerciseEntity> = listOf(
        // CHEST
        ExerciseEntity(
            name = "Barbell Bench Press",
            muscleGroup = "Chest",
            difficulty = "Intermediate",
            equipment = "Barbell & Bench",
            targetMuscles = "Mid chest, front delts, triceps",
            instructions = "1. Lie flat with eyes under the bar and shoulder blades retracted.\n2. Plant feet firmly and grip slightly wider than shoulder width.\n3. Unrack and lower the bar smoothly to mid-chest with elbows tucked ~45°.\n4. Press up explosively to full lockout without bouncing.",
            defaultSets = 4,
            defaultReps = 8,
            caloriesPerSet = 14
        ),
        ExerciseEntity(
            name = "Incline Dumbbell Press",
            muscleGroup = "Chest",
            difficulty = "Intermediate",
            equipment = "Dumbbells & Incline Bench",
            targetMuscles = "Upper chest, anterior deltoids",
            instructions = "1. Set bench to a 30° incline.\n2. Press dumbbells from chest level upward in a slight arc.\n3. Lower slowly for 2–3 seconds until elbows dip slightly below chest line.\n4. Keep core braced and shoulders packed back.",
            defaultSets = 3,
            defaultReps = 10,
            caloriesPerSet = 12
        ),
        ExerciseEntity(
            name = "Push-Ups",
            muscleGroup = "Chest",
            difficulty = "Beginner",
            equipment = "Bodyweight",
            targetMuscles = "Chest, triceps, core stabilizers",
            instructions = "1. Place hands slightly wider than shoulders in a straight high plank.\n2. Brace glutes and abs to prevent hips from sagging.\n3. Lower your chest until hovering just above the floor.\n4. Push firmly through palms back to start.",
            defaultSets = 3,
            defaultReps = 15,
            caloriesPerSet = 10
        ),
        ExerciseEntity(
            name = "Cable Chest Fly",
            muscleGroup = "Chest",
            difficulty = "Beginner",
            equipment = "Cable Machine",
            targetMuscles = "Inner & outer pectorals",
            instructions = "1. Set pulleys at chest height and step forward into a split stance.\n2. Maintain a soft bend in your elbows.\n3. Bring hands together in a wide hugging arc and squeeze for 1 second.\n4. Open arms slowly under full tension.",
            defaultSets = 3,
            defaultReps = 12,
            caloriesPerSet = 9
        ),

        // BACK
        ExerciseEntity(
            name = "Pull-Ups",
            muscleGroup = "Back",
            difficulty = "Advanced",
            equipment = "Pull-Up Bar",
            targetMuscles = "Lats, rhomboids, biceps",
            instructions = "1. Hang from the bar with an overhand grip slightly wider than shoulders.\n2. Depress shoulder blades down before pulling.\n3. Drive elbows toward your ribs until your chin clears the bar.\n4. Lower all the way down with control.",
            defaultSets = 3,
            defaultReps = 8,
            caloriesPerSet = 13
        ),
        ExerciseEntity(
            name = "Bent-Over Barbell Row",
            muscleGroup = "Back",
            difficulty = "Intermediate",
            equipment = "Barbell",
            targetMuscles = "Mid back, lats, rear delts",
            instructions = "1. Hinge at hips until torso is ~45° with a neutral spine.\n2. Hold the bar just outside knee width.\n3. Pull the bar to your lower ribcage while squeezing shoulder blades.\n4. Lower cleanly without rounding your lower back.",
            defaultSets = 4,
            defaultReps = 10,
            caloriesPerSet = 15
        ),
        ExerciseEntity(
            name = "Lat Pulldown",
            muscleGroup = "Back",
            difficulty = "Beginner",
            equipment = "Cable Machine",
            targetMuscles = "Latissimus dorsi, teres major",
            instructions = "1. Lock thighs under the support pad and grip bar wide.\n2. Lean back slightly with chest proud.\n3. Pull the bar smoothly down to the upper chest.\n4. Return upward slowly until lats fully stretch.",
            defaultSets = 3,
            defaultReps = 12,
            caloriesPerSet = 11
        ),
        ExerciseEntity(
            name = "Single-Arm Dumbbell Row",
            muscleGroup = "Back",
            difficulty = "Beginner",
            equipment = "Dumbbell & Bench",
            targetMuscles = "Unilateral lats, mid-traps, core",
            instructions = "1. Brace one hand and knee on a flat bench, keeping back flat.\n2. Pull dumbbell toward your hip pocket, elbow close to body.\n3. Pause at the top and squeeze your back.\n4. Lower completely to feel a deep stretch.",
            defaultSets = 3,
            defaultReps = 12,
            caloriesPerSet = 11
        ),

        // SHOULDERS
        ExerciseEntity(
            name = "Overhead Dumbbell Press",
            muscleGroup = "Shoulders",
            difficulty = "Intermediate",
            equipment = "Dumbbells",
            targetMuscles = "Front & side delts, triceps",
            instructions = "1. Sit tall or stand braced holding dumbbells at ear level.\n2. Keep forearms vertical and ribs tucked.\n3. Press straight overhead until arms are locked.\n4. Lower under control back to shoulder height.",
            defaultSets = 4,
            defaultReps = 10,
            caloriesPerSet = 12
        ),
        ExerciseEntity(
            name = "Lateral Raises",
            muscleGroup = "Shoulders",
            difficulty = "Beginner",
            equipment = "Dumbbells",
            targetMuscles = "Lateral deltoids",
            instructions = "1. Stand tall with light dumbbells at your sides.\n2. Slightly hinge forward with soft elbows.\n3. Raise arms out to the sides until parallel with shoulders.\n4. Lower slowly in 3 seconds without swinging.",
            defaultSets = 3,
            defaultReps = 15,
            caloriesPerSet = 8
        ),
        ExerciseEntity(
            name = "Face Pulls",
            muscleGroup = "Shoulders",
            difficulty = "Beginner",
            equipment = "Cable Rope",
            targetMuscles = "Rear delts, rotator cuff, upper back",
            instructions = "1. Set cable rope at upper-chest to eye level.\n2. Pull rope toward your forehead while flaring elbows high.\n3. Externally rotate hands at the end position.\n4. Hold 1 second and release smoothly.",
            defaultSets = 3,
            defaultReps = 15,
            caloriesPerSet = 8
        ),
        ExerciseEntity(
            name = "Arnold Press",
            muscleGroup = "Shoulders",
            difficulty = "Intermediate",
            equipment = "Dumbbells",
            targetMuscles = "Full deltoid complex",
            instructions = "1. Start holding dumbbells in front of face with palms facing you.\n2. Rotate palms outward as you press upward.\n3. Lock out gently at the top without shrugging.\n4. Reverse the motion on the way down.",
            defaultSets = 3,
            defaultReps = 10,
            caloriesPerSet = 11
        ),

        // ARMS
        ExerciseEntity(
            name = "Dumbbell Bicep Curls",
            muscleGroup = "Arms",
            difficulty = "Beginner",
            equipment = "Dumbbells",
            targetMuscles = "Biceps brachii, forearms",
            instructions = "1. Stand tall with elbows pinned gently by your sides.\n2. Curl weights up while supinating palms upward.\n3. Squeeze biceps firmly at peak contraction.\n4. Lower fully without letting shoulders swing forward.",
            defaultSets = 3,
            defaultReps = 12,
            caloriesPerSet = 8
        ),
        ExerciseEntity(
            name = "Hammer Curls",
            muscleGroup = "Arms",
            difficulty = "Beginner",
            equipment = "Dumbbells",
            targetMuscles = "Brachialis, brachioradialis, biceps",
            instructions = "1. Hold dumbbells with a neutral palms-facing-in grip.\n2. Keep upper arms stationary throughout the rep.\n3. Lift dumbbells toward front shoulders.\n4. Lower slowly to full extension.",
            defaultSets = 3,
            defaultReps = 12,
            caloriesPerSet = 8
        ),
        ExerciseEntity(
            name = "Tricep Rope Pushdowns",
            muscleGroup = "Arms",
            difficulty = "Beginner",
            equipment = "Cable Rope",
            targetMuscles = "Triceps lateral & long head",
            instructions = "1. Grip the rope with elbows tucked firmly against ribs.\n2. Extend arms downward and spread the rope ends apart.\n3. Hold a crisp squeeze at the bottom.\n4. Return slowly until forearms are just above parallel.",
            defaultSets = 3,
            defaultReps = 12,
            caloriesPerSet = 9
        ),
        ExerciseEntity(
            name = "Overhead Tricep Extension",
            muscleGroup = "Arms",
            difficulty = "Intermediate",
            equipment = "Dumbbell",
            targetMuscles = "Triceps long head",
            instructions = "1. Hold one dumbbell vertically overhead with both hands.\n2. Keep elbows pointing forward and core braced.\n3. Bend elbows to lower weight gently behind your head.\n4. Press back up to full lockout.",
            defaultSets = 3,
            defaultReps = 10,
            caloriesPerSet = 9
        ),

        // LEGS
        ExerciseEntity(
            name = "Barbell Back Squat",
            muscleGroup = "Legs",
            difficulty = "Intermediate",
            equipment = "Barbell & Rack",
            targetMuscles = "Quads, glutes, hamstrings, core",
            instructions = "1. Rest barbell across upper traps and set feet shoulder-width.\n2. Take a deep breath and brace your midsection.\n3. Sit down and back until thighs reach parallel or below.\n4. Drive firmly through mid-foot to stand tall.",
            defaultSets = 4,
            defaultReps = 8,
            caloriesPerSet = 18
        ),
        ExerciseEntity(
            name = "Romanian Deadlift",
            muscleGroup = "Legs",
            difficulty = "Intermediate",
            equipment = "Barbell or Dumbbells",
            targetMuscles = "Hamstrings, glutes, lower back",
            instructions = "1. Stand holding weights in front of thighs with soft knees.\n2. Push hips straight back while keeping bar close to legs.\n3. Stop when you feel a strong hamstring stretch (~mid-shin).\n4. Drive hips forward to return upright.",
            defaultSets = 3,
            defaultReps = 10,
            caloriesPerSet = 16
        ),
        ExerciseEntity(
            name = "Walking Lunges",
            muscleGroup = "Legs",
            difficulty = "Beginner",
            equipment = "Bodyweight or Dumbbells",
            targetMuscles = "Quads, glutes, balance",
            instructions = "1. Step forward into a long stride with upright torso.\n2. Lower back knee smoothly toward the floor.\n3. Push through the front heel to step into the next lunge.\n4. Alternate legs steadily.",
            defaultSets = 3,
            defaultReps = 12,
            caloriesPerSet = 14
        ),
        ExerciseEntity(
            name = "Standing Calf Raises",
            muscleGroup = "Legs",
            difficulty = "Beginner",
            equipment = "Bodyweight or Step",
            targetMuscles = "Gastrocnemius & soleus",
            instructions = "1. Stand with balls of feet on an elevated edge or flat floor.\n2. Rise smoothly onto your toes as high as possible.\n3. Pause 1 second at the top contraction.\n4. Lower heels slowly for a full stretch.",
            defaultSets = 4,
            defaultReps = 15,
            caloriesPerSet = 7
        ),

        // CORE
        ExerciseEntity(
            name = "Forearm Plank",
            muscleGroup = "Core",
            difficulty = "Beginner",
            equipment = "Bodyweight",
            targetMuscles = "Transverse abdominis, shoulders, glutes",
            instructions = "1. Place elbows directly under shoulders with forearms flat.\n2. Form a rigid straight line from head to heels.\n3. Squeeze glutes and draw belly button toward spine.\n4. Breathe steadily for 30–60 seconds per set.",
            defaultSets = 3,
            defaultReps = 45,
            caloriesPerSet = 9
        ),
        ExerciseEntity(
            name = "Hanging Knee Raises",
            muscleGroup = "Core",
            difficulty = "Intermediate",
            equipment = "Pull-Up Bar",
            targetMuscles = "Lower abs, hip flexors, grip",
            instructions = "1. Hang steady from a bar without swinging.\n2. Curl your pelvis upward while bringing knees toward chest.\n3. Pause briefly at the top.\n4. Lower knees smoothly with full control.",
            defaultSets = 3,
            defaultReps = 12,
            caloriesPerSet = 10
        ),
        ExerciseEntity(
            name = "Russian Twists",
            muscleGroup = "Core",
            difficulty = "Beginner",
            equipment = "Bodyweight or Medicine Ball",
            targetMuscles = "Obliques, rectus abdominis",
            instructions = "1. Sit with knees bent and lean torso back ~45°.\n2. Keep spine long and optionally hover feet.\n3. Rotate shoulders side to side smoothly, tapping beside each hip.\n4. Control the rotation with your core, not arms.",
            defaultSets = 3,
            defaultReps = 20,
            caloriesPerSet = 10
        ),
        ExerciseEntity(
            name = "Dead Bug",
            muscleGroup = "Core",
            difficulty = "Beginner",
            equipment = "Mat / Bodyweight",
            targetMuscles = "Deep core stabilizers",
            instructions = "1. Lie on your back with arms up and knees bent at 90°.\n2. Press your lower back firmly into the mat.\n3. Slowly extend opposite arm and leg close to the floor.\n4. Return to center and switch sides.",
            defaultSets = 3,
            defaultReps = 12,
            caloriesPerSet = 8
        )
    )

    val muscleGroups = listOf("All", "Chest", "Back", "Shoulders", "Arms", "Legs", "Core")
    val mealTypes = listOf("Breakfast", "Lunch", "Dinner", "Snack")
    val allInterests = listOf(
        "Strength Training",
        "Hypertrophy",
        "HIIT",
        "Running",
        "Calisthenics",
        "Mobility",
        "Yoga",
        "Cycling",
        "Fat Loss",
        "Endurance"
    )
    val activityLevels = listOf("Lightly Active", "Moderately Active", "Very Active", "Athlete")
    val preferredTimes = listOf("Morning", "Midday", "Evening", "Flexible")
    val fitnessGoals = listOf(
        "Build Lean Muscle",
        "Lose Body Fat",
        "Improve Endurance",
        "General Fitness",
        "Boost Strength"
    )
}
