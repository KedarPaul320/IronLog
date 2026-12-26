package com.example.data.catalog

import com.example.data.model.ExerciseCatalogItem
import com.example.data.model.ExerciseType
import com.example.data.model.Routine
import com.example.data.model.RoutineExercise
import com.example.data.model.RoutineSet
import com.example.data.model.SetType

object ExerciseCatalog {

    val muscleGroups: List<String> = listOf(
        "Chest",
        "Back",
        "Shoulders",
        "Biceps",
        "Triceps",
        "Quads",
        "Hamstrings",
        "Glutes",
        "Calves",
        "Core",
        "Forearms",
        "Full Body",
        "Cardio",
    )

    val equipmentTypes: List<String> = listOf(
        "Barbell",
        "Dumbbell",
        "Machine",
        "Cable",
        "Bodyweight",
        "Kettlebell",
        "Resistance Band",
        "Other",
    )

    val popularExerciseIds: Set<String> = setOf(
        "bench_press_barbell",
        "bench_press_dumbbell",
        "bent_over_row_barbell",
        "dumbbell_curl",
        "cable_crossover",
        "deadlift_barbell",
        "face_pull",
        "hammer_curl_db",
        "incline_press_dumbbell",
        "lat_pulldown_cable",
        "lateral_raise_db",
        "leg_extension_machine",
        "leg_press_machine",
        "lying_leg_curl",
        "seated_cable_row",
        "seated_leg_curl",
        "ohp_dumbbell",
        "squat_barbell",
        "triceps_rope_pushdown",
    )

    val builtInExercises: List<ExerciseCatalogItem> = listOf(
        // WARM UP & MOBILITY
        ExerciseCatalogItem("ex_warm_up", "Warm Up", "Full Body", listOf("Cardio"), "Bodyweight", ExerciseType.DURATION, "1. Perform dynamic movements like arm circles, leg swings, jumping jacks, and high knees.\n2. Keep intensity light to raise heart rate and lubricate joints.\n3. Spend 5 minutes before heavy lifting."),
        ExerciseCatalogItem("stretching", "Stretching", "Full Body", listOf(), "Bodyweight", ExerciseType.DURATION, "1. Hold each stretch smoothly without bouncing.\n2. Breathe deeply and relax into the end range for 20 to 30 seconds."),

        // CHEST
        ExerciseCatalogItem("bench_press_barbell", "Bench Press (Barbell)", "Chest", listOf("Triceps", "Shoulders"), "Barbell", ExerciseType.WEIGHT_REPS, "1. Lie flat on the bench with feet planted firmly and shoulder blades retracted.\n2. Grip the bar slightly wider than shoulder width and unrack over your chest.\n3. Lower the bar with control to touch your lower chest.\n4. Pause briefly and press explosively back to lockout."),
        ExerciseCatalogItem("incline_bench_barbell", "Incline Bench Press (Barbell)", "Chest", listOf("Shoulders", "Triceps"), "Barbell", ExerciseType.WEIGHT_REPS, "1. Set the bench to a 30-degree incline and retract your shoulder blades.\n2. Lower the barbell smoothly to your upper chest.\n3. Drive the bar straight up to lockout without lifting your hips."),
        ExerciseCatalogItem("bench_press_dumbbell", "Bench Press (Dumbbell)", "Chest", listOf("Triceps", "Shoulders"), "Dumbbell", ExerciseType.WEIGHT_REPS, "1. Press dumbbells over your chest with palms facing forward.\n2. Lower with elbows at roughly 45 degrees until you feel a deep chest stretch.\n3. Press back up and slightly inward."),
        ExerciseCatalogItem("incline_press_dumbbell", "Incline Bench Press (Dumbbell)", "Chest", listOf("Shoulders", "Triceps"), "Dumbbell", ExerciseType.WEIGHT_REPS, "1. Set an incline bench to 30 degrees and hold dumbbells above your upper chest.\n2. Slowly lower the dumbbells as far as comfortable to feel a stretch in your upper chest.\n3. Press smoothly upward until arms are extended."),
        ExerciseCatalogItem("decline_bench_barbell", "Decline Bench Press (Barbell)", "Chest", listOf("Triceps", "Shoulders"), "Barbell", ExerciseType.WEIGHT_REPS, "1. Lock your feet on a decline bench and unrack the bar.\n2. Lower with control toward your lower sternum and press back up."),
        ExerciseCatalogItem("bench_press_smith", "Bench Press (Smith Machine)", "Chest", listOf("Triceps", "Shoulders"), "Machine", ExerciseType.WEIGHT_REPS, "1. Align mid-chest under the Smith bar path.\n2. Unhook, lower under control to chest, and press cleanly."),
        ExerciseCatalogItem("incline_chest_press_machine", "Incline Chest Press (Machine)", "Chest", listOf("Shoulders", "Triceps"), "Machine", ExerciseType.WEIGHT_REPS, "1. Adjust the seat so handles sit in line with your upper chest.\n2. Press forward smoothly and control the return for a deep stretch."),
        ExerciseCatalogItem("cable_crossover", "Cable Fly Crossovers", "Chest", listOf("Shoulders"), "Cable", ExerciseType.WEIGHT_REPS, "1. Set both pulleys high or chest-level and step forward into a staggered stance.\n2. Keep a slight bend in your elbows and sweep handles together in front of your chest.\n3. Slowly open arms back to feel a strong stretch across your pecs."),
        ExerciseCatalogItem("low_cable_fly", "Low Cable Fly Crossovers", "Chest", listOf("Shoulders"), "Cable", ExerciseType.WEIGHT_REPS, "1. Set pulleys to the lowest notch and grip handles with palms forward.\n2. Sweep handles upward and inward to upper chest height."),
        ExerciseCatalogItem("pec_deck_machine", "Butterfly (Pec Deck)", "Chest", listOf("Shoulders"), "Machine", ExerciseType.WEIGHT_REPS, "1. Sit tall with chest pressed proud and elbows slightly bent.\n2. Bring handles together smoothly, squeeze your pecs, and control the eccentric."),
        ExerciseCatalogItem("chest_fly_dumbbell", "Chest Fly (Dumbbell)", "Chest", listOf("Shoulders"), "Dumbbell", ExerciseType.WEIGHT_REPS, "1. Lie on a flat bench holding dumbbells over your chest with soft elbows.\n2. Lower weights in a wide arc until chest is stretched, then sweep back together."),
        ExerciseCatalogItem("chest_dip", "Chest Dip", "Chest", listOf("Triceps", "Shoulders"), "Bodyweight", ExerciseType.WEIGHT_REPS, "1. Grip parallel bars and lean torso forward 20 to 30 degrees.\n2. Lower under control until upper arms are parallel to the floor, then press up."),
        ExerciseCatalogItem("push_up", "Push Up", "Chest", listOf("Triceps", "Core"), "Bodyweight", ExerciseType.BODYWEIGHT_REPS, "1. Place hands slightly wider than shoulders in a rigid plank.\n2. Lower chest near the floor keeping elbows at 45 degrees and press up."),
        ExerciseCatalogItem("chest_press_machine", "Chest Press (Machine)", "Chest", listOf("Triceps", "Shoulders"), "Machine", ExerciseType.WEIGHT_REPS, "1. Adjust seat so handles align with mid-chest.\n2. Press forward smoothly and control the negative without slamming the stack."),
        ExerciseCatalogItem("floor_press_barbell", "Floor Press (Barbell)", "Chest", listOf("Triceps"), "Barbell", ExerciseType.WEIGHT_REPS, "1. Lie on the floor under a rack and grip the barbell.\n2. Lower until upper arms gently touch the floor, pause, and press to lockout."),

        // BACK
        ExerciseCatalogItem("deadlift_barbell", "Deadlift (Barbell)", "Back", listOf("Hamstrings", "Glutes", "Forearms"), "Barbell", ExerciseType.WEIGHT_REPS, "1. Stand with midfoot under the bar and hip-width stance.\n2. Hinge down, grip bar outside legs, brace lats and core.\n3. Drive feet into the floor to stand tall, keeping the bar close to your body."),
        ExerciseCatalogItem("pull_up", "Pull Up", "Back", listOf("Biceps", "Forearms"), "Bodyweight", ExerciseType.WEIGHT_REPS, "1. Hang from a bar with a slightly wider than shoulder-width overhand grip.\n2. Drive elbows down toward your hips until your chin clears the bar.\n3. Lower with control to a full dead hang."),
        ExerciseCatalogItem("chin_up", "Chin Up", "Back", listOf("Biceps"), "Bodyweight", ExerciseType.WEIGHT_REPS, "1. Hang with a shoulder-width underhand grip.\n2. Pull chest toward the bar squeezing biceps and lats, then lower slowly."),
        ExerciseCatalogItem("lat_pulldown_cable", "Lat Pulldown (Cable)", "Back", listOf("Biceps"), "Cable", ExerciseType.WEIGHT_REPS, "1. Lock knees under the pad and grip the bar wider than shoulder width.\n2. Lean back slightly and pull the bar to your upper chest.\n3. Control the bar back up to a full lat stretch."),
        ExerciseCatalogItem("lat_pulldown_close_grip", "Lat Pulldown - Close Grip (Cable)", "Back", listOf("Biceps"), "Cable", ExerciseType.WEIGHT_REPS, "1. Attach a V-bar handle and pull straight down toward your upper sternum.\n2. Keep elbows close to your ribs and fully stretch at the top."),
        ExerciseCatalogItem("bent_over_row_barbell", "Bent Over Row (Barbell)", "Back", listOf("Biceps", "Forearms"), "Barbell", ExerciseType.WEIGHT_REPS, "1. Hinge hips back to a 45-degree torso angle with a flat back.\n2. Pull the barbell toward your lower ribs squeezing shoulder blades together.\n3. Lower smoothly without jerking your torso."),
        ExerciseCatalogItem("pendlay_row_barbell", "Pendlay Row (Barbell)", "Back", listOf("Biceps", "Core"), "Barbell", ExerciseType.WEIGHT_REPS, "1. Set torso nearly parallel to the floor with barbell resting on plates.\n2. Row explosively to your lower chest and return bar to a dead stop each rep."),
        ExerciseCatalogItem("seated_cable_row", "Seated Cable Row - V Grip (Cable)", "Back", listOf("Biceps"), "Cable", ExerciseType.WEIGHT_REPS, "1. Sit tall with knees slightly bent and grip the V-handle.\n2. Pull handle to your lower ribs squeezing your mid-back, then stretch forward with control."),
        ExerciseCatalogItem("single_arm_row_db", "Dumbbell Row", "Back", listOf("Biceps", "Forearms"), "Dumbbell", ExerciseType.WEIGHT_REPS, "1. Brace one hand and knee on a bench with a flat back.\n2. Pull the dumbbell back in an arc toward your hip.\n3. Lower slowly to feel a deep lat stretch."),
        ExerciseCatalogItem("t_bar_row", "T-Bar Row", "Back", listOf("Biceps", "Shoulders"), "Machine", ExerciseType.WEIGHT_REPS, "1. Brace your torso and grip the neutral handles.\n2. Row handles toward your chest focusing on full scapular retraction."),
        ExerciseCatalogItem("chest_supported_row", "Iso-Lateral Row (Machine)", "Back", listOf("Biceps"), "Machine", ExerciseType.WEIGHT_REPS, "1. Keep chest pressed firmly against the pad.\n2. Drive elbows straight back and squeeze mid-back muscles."),
        ExerciseCatalogItem("straight_arm_pulldown", "Straight Arm Lat Pulldown (Cable)", "Back", listOf("Core"), "Cable", ExerciseType.WEIGHT_REPS, "1. Stand back from a high pulley with arms nearly straight.\n2. Sweep bar or rope down to your thighs using your lats."),
        ExerciseCatalogItem("shrug_dumbbell", "Shrug (Dumbbell)", "Back", listOf("Forearms"), "Dumbbell", ExerciseType.WEIGHT_REPS, "1. Hold heavy dumbbells at your sides with arms straight.\n2. Elevate your shoulders straight toward your ears, pause 1 second, and lower slowly."),
        ExerciseCatalogItem("shrug_barbell", "Shrug (Barbell)", "Back", listOf("Forearms"), "Barbell", ExerciseType.WEIGHT_REPS, "1. Hold a barbell at thigh level with shoulder-width grip.\n2. Shrug traps straight upward without rolling your shoulders."),
        ExerciseCatalogItem("back_extension_hyper", "Back Extension (Hyperextension)", "Back", listOf("Glutes", "Hamstrings"), "Bodyweight", ExerciseType.BODYWEIGHT_REPS, "1. Anchor heels and hinge forward at the hips over the pad.\n2. Extend smoothly until your body forms a straight line."),
        ExerciseCatalogItem("face_pull", "Face Pull", "Shoulders", listOf("Back"), "Cable", ExerciseType.WEIGHT_REPS, "1. Set a rope at face height and pull toward your forehead.\n2. Externally rotate hands at the end so thumbs point backward."),

        // SHOULDERS
        ExerciseCatalogItem("ohp_barbell", "Overhead Press (Barbell)", "Shoulders", listOf("Triceps", "Core"), "Barbell", ExerciseType.WEIGHT_REPS, "1. Unrack barbell at upper chest height with forearms vertical.\n2. Brace glutes and core, press bar straight overhead past your chin.\n3. Lock out with bar stacked over midfoot and lower with control."),
        ExerciseCatalogItem("ohp_dumbbell", "Shoulder Press (Dumbbell)", "Shoulders", listOf("Triceps"), "Dumbbell", ExerciseType.WEIGHT_REPS, "1. Sit upright with dumbbells at ear level and elbows slightly forward.\n2. Press overhead to near-lockout without overarching your lower back.\n3. Lower smoothly back to ear level."),
        ExerciseCatalogItem("shoulder_press_machine", "Seated Shoulder Press (Machine)", "Shoulders", listOf("Triceps"), "Machine", ExerciseType.WEIGHT_REPS, "1. Set seat height so handles begin near shoulder height.\n2. Press smoothly upward and lower with control."),
        ExerciseCatalogItem("arnold_press_db", "Arnold Press (Dumbbell)", "Shoulders", listOf("Triceps"), "Dumbbell", ExerciseType.WEIGHT_REPS, "1. Start with dumbbells in front of shoulders, palms facing you.\n2. Rotate palms outward as you press overhead, then reverse on the way down."),
        ExerciseCatalogItem("lateral_raise_db", "Lateral Raise (Dumbbell)", "Shoulders", listOf(), "Dumbbell", ExerciseType.WEIGHT_REPS, "1. Stand tall with dumbbells at your sides and a slight elbow bend.\n2. Raise arms out to shoulder height keeping the movement slow and controlled.\n3. Avoid swinging momentum as your shoulders start to burn."),
        ExerciseCatalogItem("lateral_raise_cable", "Lateral Raise (Cable)", "Shoulders", listOf(), "Cable", ExerciseType.WEIGHT_REPS, "1. Set pulley to wrist height and stand sideways to the stack.\n2. Sweep arm smoothly up to shoulder height with constant cable tension."),
        ExerciseCatalogItem("rear_delt_fly_machine", "Rear Delt Reverse Fly (Machine)", "Shoulders", listOf("Back"), "Machine", ExerciseType.WEIGHT_REPS, "1. Sit facing the pec-deck pad with arms extended forward.\n2. Sweep handles backward leading with elbows to isolate rear deltoids."),
        ExerciseCatalogItem("rear_delt_fly_cable", "Rear Delt Reverse Fly (Cable)", "Shoulders", listOf("Back"), "Cable", ExerciseType.WEIGHT_REPS, "1. Cross opposite high cables in front of your chest.\n2. Pull arms diagonally back and out squeezing your rear delts."),
        ExerciseCatalogItem("front_raise_db", "Front Raise (Dumbbell)", "Shoulders", listOf("Chest"), "Dumbbell", ExerciseType.WEIGHT_REPS, "1. Stand tall and raise dumbbells smoothly in front of you to eye height.\n2. Lower under control without leaning back."),
        ExerciseCatalogItem("upright_row_cable", "Upright Row (Cable)", "Shoulders", listOf("Back"), "Cable", ExerciseType.WEIGHT_REPS, "1. Grip a straight bar or rope at shoulder width.\n2. Pull elbows upward to chest height keeping the bar close to your torso."),

        // BICEPS
        ExerciseCatalogItem("barbell_curl", "Bicep Curl (Barbell)", "Biceps", listOf("Forearms"), "Barbell", ExerciseType.WEIGHT_REPS, "1. Stand tall gripping a barbell at shoulder width with palms up.\n2. Keep elbows pinned to your sides and curl cleanly to shoulder height.\n3. Lower slowly to full extension."),
        ExerciseCatalogItem("ez_bar_curl", "EZ Bar Biceps Curl", "Biceps", listOf("Forearms"), "Barbell", ExerciseType.WEIGHT_REPS, "1. Grip the cambered EZ bar for natural wrist alignment.\n2. Curl strictly without body English and squeeze biceps at the top."),
        ExerciseCatalogItem("dumbbell_curl", "Bicep Curl (Dumbbell)", "Biceps", listOf("Forearms"), "Dumbbell", ExerciseType.WEIGHT_REPS, "1. Hold dumbbells at your sides and curl upward while supinating your wrists.\n2. Squeeze biceps hard at top and lower under control."),
        ExerciseCatalogItem("hammer_curl_db", "Hammer Curl (Dumbbell)", "Biceps", listOf("Forearms"), "Dumbbell", ExerciseType.WEIGHT_REPS, "1. Hold dumbbells with a neutral palms-in grip.\n2. Curl smoothly toward shoulders keeping elbows tucked."),
        ExerciseCatalogItem("incline_db_curl", "Seated Incline Curl (Dumbbell)", "Biceps", listOf(), "Dumbbell", ExerciseType.WEIGHT_REPS, "1. Sit back on a 45-degree incline bench letting arms hang straight down.\n2. Curl dumbbells up while keeping elbows behind your torso for maximum stretch."),
        ExerciseCatalogItem("preacher_curl", "Preacher Curl (Machine)", "Biceps", listOf(), "Machine", ExerciseType.WEIGHT_REPS, "1. Rest upper arms firmly flat on the preacher pad.\n2. Curl smoothly upward and lower slowly to full stretch."),
        ExerciseCatalogItem("preacher_curl_barbell", "Preacher Curl (Barbell)", "Biceps", listOf("Forearms"), "Barbell", ExerciseType.WEIGHT_REPS, "1. Lock triceps onto the preacher bench pad with an EZ bar.\n2. Curl smoothly without lifting elbows off the pad."),
        ExerciseCatalogItem("concentration_curl", "Concentration Curl", "Biceps", listOf(), "Dumbbell", ExerciseType.WEIGHT_REPS, "1. Sit on a bench bracing your working elbow against your inner thigh.\n2. Curl dumbbell strictly toward your shoulder and squeeze."),
        ExerciseCatalogItem("spider_curl_db", "Spider Curl (Dumbbell)", "Biceps", listOf(), "Dumbbell", ExerciseType.WEIGHT_REPS, "1. Lie chest-down on an incline bench with arms hanging straight.\n2. Curl dumbbells up squeezing your biceps hard at peak contraction."),
        ExerciseCatalogItem("cable_bicep_curl", "Bicep Curl (Cable)", "Biceps", listOf("Forearms"), "Cable", ExerciseType.WEIGHT_REPS, "1. Attach a straight or EZ bar to a low pulley.\n2. Curl smoothly under continuous cable tension."),
        ExerciseCatalogItem("zottman_curl_db", "Zottman Curl (Dumbbell)", "Biceps", listOf("Forearms"), "Dumbbell", ExerciseType.WEIGHT_REPS, "1. Grab a pair of dumbbells, stand tall, and position your arms to your sides.\n2. Have the weights in front of your upper thighs with your palms facing forward.\n3. Engage your abs and take a breath.\n4. Curl the dumbbells up until your wrists are slightly higher than your elbows, and breathe out.\n5. As you reach the top position, rotate your wrists 180 degrees and lower the dumbbells to the starting position with your palms facing down.\n6. Rotate your wrists again and repeat."),

        // TRICEPS
        ExerciseCatalogItem("triceps_rope_pushdown", "Triceps Rope Pushdown", "Triceps", listOf(), "Cable", ExerciseType.WEIGHT_REPS, "1. Grip a rope attached to a high pulley and tuck elbows at your sides.\n2. Extend your arms fully on each rep and flare the rope apart at the bottom.\n3. Slowly bend elbows during the negative portion to keep tension on the triceps."),
        ExerciseCatalogItem("triceps_pushdown_bar", "Triceps Pushdown", "Triceps", listOf(), "Cable", ExerciseType.WEIGHT_REPS, "1. Grip a straight or V-bar at a high pulley with elbows locked to your ribs.\n2. Press straight down to full elbow extension and control the return."),
        ExerciseCatalogItem("overhead_triceps_cable", "Overhead Triceps Extension (Cable)", "Triceps", listOf(), "Cable", ExerciseType.WEIGHT_REPS, "1. Face away from the pulley holding a rope behind your head.\n2. Extend elbows smoothly forward and upward to full lockout.\n3. Lower slowly for a deep long-head tricep stretch."),
        ExerciseCatalogItem("skullcrusher_ez", "Skullcrusher (Barbell)", "Triceps", listOf(), "Barbell", ExerciseType.WEIGHT_REPS, "1. Lie flat on a bench holding an EZ bar over your shoulders.\n2. Angle upper arms slightly back and lower bar behind your forehead.\n3. Extend cleanly to lockout."),
        ExerciseCatalogItem("skullcrusher_db", "Skullcrusher (Dumbbell)", "Triceps", listOf(), "Dumbbell", ExerciseType.WEIGHT_REPS, "1. Lie flat holding dumbbells above shoulders with neutral grip.\n2. Lower weights beside ears and extend elbows smoothly."),
        ExerciseCatalogItem("close_grip_bench", "Bench Press - Close Grip (Barbell)", "Triceps", listOf("Chest", "Shoulders"), "Barbell", ExerciseType.WEIGHT_REPS, "1. Grip the barbell at shoulder width and tuck elbows close to your ribs.\n2. Lower bar to lower chest and press powerfully to lockout."),
        ExerciseCatalogItem("triceps_dip_machine", "Seated Dip Machine", "Triceps", listOf("Chest"), "Machine", ExerciseType.WEIGHT_REPS, "1. Keep torso upright and grip handles firmly.\n2. Press straight down to full extension and control the return."),
        ExerciseCatalogItem("triceps_dip", "Triceps Dip", "Triceps", listOf("Chest", "Shoulders"), "Bodyweight", ExerciseType.WEIGHT_REPS, "1. Keep torso upright on parallel bars.\n2. Descend smoothly to 90 degrees and drive straight up."),
        ExerciseCatalogItem("single_arm_pushdown", "Single Arm Triceps Pushdown (Cable)", "Triceps", listOf(), "Cable", ExerciseType.WEIGHT_REPS, "1. Grip a single handle with elbow pinned to your side.\n2. Extend arm completely downward and squeeze the tricep."),
        ExerciseCatalogItem("triceps_kickback_cable", "Triceps Kickback (Cable)", "Triceps", listOf(), "Cable", ExerciseType.WEIGHT_REPS, "1. Hinge torso forward holding a cable handle with upper arm parallel to the floor.\n2. Extend forearm straight back to full lockout."),

        // QUADS
        ExerciseCatalogItem("squat_barbell", "Squat (Barbell)", "Quads", listOf("Glutes", "Core"), "Barbell", ExerciseType.WEIGHT_REPS, "1. Position barbell securely across upper traps or rear delts and unrack.\n2. Brace core, sit hips and knees down smoothly until thighs reach parallel or deeper.\n3. Drive through midfoot to stand tall."),
        ExerciseCatalogItem("front_squat_barbell", "Front Squat (Barbell)", "Quads", listOf("Core", "Glutes"), "Barbell", ExerciseType.WEIGHT_REPS, "1. Rest barbell across front delts with high elbows.\n2. Keep torso vertical while squatting deep and driving back up."),
        ExerciseCatalogItem("squat_smith", "Squat (Smith Machine)", "Quads", listOf("Glutes"), "Machine", ExerciseType.WEIGHT_REPS, "1. Position feet slightly forward of the bar for quad focus.\n2. Squat smoothly to full depth and drive upward."),
        ExerciseCatalogItem("leg_press_machine", "Leg Press (Machine)", "Quads", listOf("Glutes", "Hamstrings"), "Machine", ExerciseType.WEIGHT_REPS, "1. Place feet shoulder-width on the sled and keep your lower back glued to the pad.\n2. Lower the sled deeply under control and press through your whole foot."),
        ExerciseCatalogItem("hack_squat_machine", "Hack Squat (Machine)", "Quads", listOf("Glutes"), "Machine", ExerciseType.WEIGHT_REPS, "1. Brace shoulders under pads and place feet low-to-mid on the platform.\n2. Descend to full knee flexion and drive straight up."),
        ExerciseCatalogItem("pendulum_squat", "Pendulum Squat (Machine)", "Quads", listOf("Glutes"), "Machine", ExerciseType.WEIGHT_REPS, "1. Position feet low on the sled and descend through the curved arc to full depth.\n2. Drive smoothly up without locking knees abruptly."),
        ExerciseCatalogItem("bulgarian_split_squat", "Bulgarian Split Squat (Dumbbell)", "Quads", listOf("Glutes", "Hamstrings"), "Dumbbell", ExerciseType.WEIGHT_REPS, "1. Elevate rear foot on a bench behind you holding dumbbells.\n2. Drop your back knee vertically toward the floor and drive up through your front foot."),
        ExerciseCatalogItem("leg_extension_machine", "Leg Extension (Machine)", "Quads", listOf(), "Machine", ExerciseType.WEIGHT_REPS, "1. Align your knee joint with the machine's pivot point.\n2. Extend legs fully, pause 1 second at top, and lower slowly."),
        ExerciseCatalogItem("walking_lunge_db", "Walking Lunge (Dumbbell)", "Quads", listOf("Glutes", "Hamstrings"), "Dumbbell", ExerciseType.WEIGHT_REPS, "1. Step forward into 90/90 knee angles keeping torso upright.\n2. Drive through the front heel into the next stride."),
        ExerciseCatalogItem("reverse_lunge_db", "Reverse Lunge (Dumbbell)", "Quads", listOf("Glutes"), "Dumbbell", ExerciseType.WEIGHT_REPS, "1. Step one foot backward lowering back knee near the floor.\n2. Drive through the front foot to return to standing."),
        ExerciseCatalogItem("goblet_squat_kb", "Goblet Squat (Kettlebell)", "Quads", listOf("Glutes", "Core"), "Kettlebell", ExerciseType.WEIGHT_REPS, "1. Hold kettlebell tight to your chest.\n2. Sit smoothly between your knees and stand tall."),
        ExerciseCatalogItem("sissy_squat", "Sissy Squat (Weighted)", "Quads", listOf(), "Bodyweight", ExerciseType.WEIGHT_REPS, "1. Keep hips extended while leaning torso back and driving knees forward.\n2. Stand back up by contracting your quads hard."),
        ExerciseCatalogItem("zercher_squat", "Zercher Squat", "Quads", listOf("Core", "Glutes", "Back"), "Barbell", ExerciseType.WEIGHT_REPS, "1. Cradle barbell securely in the crooks of your elbows.\n2. Brace hard and squat deep between your knees."),

        // HAMSTRINGS
        ExerciseCatalogItem("rdl_barbell", "Romanian Deadlift (Barbell)", "Hamstrings", listOf("Glutes", "Back"), "Barbell", ExerciseType.WEIGHT_REPS, "1. Stand tall with a slight knee bend holding the barbell against your thighs.\n2. Push your hips straight back keeping a neutral spine until you feel a deep hamstring stretch.\n3. Drive hips forward to return to standing."),
        ExerciseCatalogItem("rdl_dumbbell", "Romanian Deadlift (Dumbbell)", "Hamstrings", listOf("Glutes"), "Dumbbell", ExerciseType.WEIGHT_REPS, "1. Slide dumbbells close to your thighs while hinging hips backward.\n2. Squeeze glutes and hamstrings to stand tall."),
        ExerciseCatalogItem("lying_leg_curl", "Lying Leg Curl (Machine)", "Hamstrings", listOf(), "Machine", ExerciseType.WEIGHT_REPS, "1. Lie face down keeping hips pressed firmly into the bench.\n2. Curl the pad smoothly toward your glutes and lower slowly."),
        ExerciseCatalogItem("seated_leg_curl", "Seated Leg Curl (Machine)", "Hamstrings", listOf(), "Machine", ExerciseType.WEIGHT_REPS, "1. Lock the lap pad tightly over your thighs.\n2. Pull the lower pad back under your seat and control the stretch."),
        ExerciseCatalogItem("nordic_curl", "Nordic Hamstrings Curls", "Hamstrings", listOf("Glutes"), "Bodyweight", ExerciseType.BODYWEIGHT_REPS, "1. Anchor ankles firmly and keep hips straight.\n2. Lower your torso forward as slowly as possible using your hamstrings."),
        ExerciseCatalogItem("good_morning_barbell", "Good Morning (Barbell)", "Hamstrings", listOf("Glutes", "Back"), "Barbell", ExerciseType.WEIGHT_REPS, "1. Place barbell across upper back like a squat.\n2. Hinge hips back with soft knees until torso is near parallel, then stand tall."),

        // GLUTES
        ExerciseCatalogItem("hip_thrust_barbell", "Hip Thrust (Barbell)", "Glutes", listOf("Hamstrings"), "Barbell", ExerciseType.WEIGHT_REPS, "1. Rest upper back against a bench with a padded barbell across your hips.\n2. Keep shins vertical at the top and drive hips into full glute squeeze."),
        ExerciseCatalogItem("glute_bridge_barbell", "Glute Bridge (Barbell)", "Glutes", listOf("Hamstrings"), "Barbell", ExerciseType.WEIGHT_REPS, "1. Lie on the floor with knees bent and bar across hips.\n2. Drive through heels squeezing glutes hard at the top."),
        ExerciseCatalogItem("glute_kickback_cable", "Glute Kickback (Cable)", "Glutes", listOf("Hamstrings"), "Cable", ExerciseType.WEIGHT_REPS, "1. Attach ankle cuff to a low pulley and brace torso.\n2. Extend leg smoothly backward squeezing the glute without overarching."),
        ExerciseCatalogItem("hip_abduction_machine", "Hip Abduction (Machine)", "Glutes", listOf(), "Machine", ExerciseType.WEIGHT_REPS, "1. Sit tall or lean slightly forward.\n2. Press knees outward against the pads and pause at outer range."),
        ExerciseCatalogItem("hip_adduction_machine", "Hip Adduction (Machine)", "Quads", listOf("Glutes"), "Machine", ExerciseType.WEIGHT_REPS, "1. Start in a comfortable stretch and squeeze knees smoothly together."),
        ExerciseCatalogItem("sumo_deadlift", "Sumo Deadlift (Barbell)", "Glutes", listOf("Quads", "Hamstrings", "Back"), "Barbell", ExerciseType.WEIGHT_REPS, "1. Take a wide stance with toes angled out and grip inside your knees.\n2. Wedge hips close to the bar, brace core, and drive floor apart."),

        // CALVES
        ExerciseCatalogItem("standing_calf_raise", "Standing Calf Raise (Machine)", "Calves", listOf(), "Machine", ExerciseType.WEIGHT_REPS, "1. Lower heels slowly into a deep 2-second bottom stretch.\n2. Press explosively high onto your big toes and pause at top."),
        ExerciseCatalogItem("standing_calf_raise_barbell", "Standing Calf Raise (Barbell)", "Calves", listOf(), "Barbell", ExerciseType.WEIGHT_REPS, "1. Place balls of feet on a raised block with barbell on upper back.\n2. Lower fully and press high onto toes."),
        ExerciseCatalogItem("seated_calf_raise", "Seated Calf Raise", "Calves", listOf(), "Machine", ExerciseType.WEIGHT_REPS, "1. Place pad over lower thighs with balls of feet on footplate.\n2. Lower into a full stretch and press up smoothly to target soleus."),
        ExerciseCatalogItem("calf_press_leg_press", "Calf Press (Machine)", "Calves", listOf(), "Machine", ExerciseType.WEIGHT_REPS, "1. Place balls of feet on lower edge of leg press sled with soft knees.\n2. Press through toes and control the full ankle stretch."),

        // CORE / ABDOMINALS
        ExerciseCatalogItem("hanging_leg_raise", "Hanging Leg Raise", "Core", listOf("Forearms"), "Bodyweight", ExerciseType.BODYWEIGHT_REPS, "1. Hang steadily from a pull-up bar without swinging.\n2. Curl your pelvis upward toward your ribs and lower under control."),
        ExerciseCatalogItem("cable_crunch", "Cable Crunch", "Core", listOf(), "Cable", ExerciseType.WEIGHT_REPS, "1. Kneel holding a rope beside your temples.\n2. Flex your spine rounding your ribs down toward your pelvis, then extend slowly."),
        ExerciseCatalogItem("ab_wheel_rollout", "Ab Wheel", "Core", listOf("Shoulders"), "Bodyweight", ExerciseType.BODYWEIGHT_REPS, "1. Kneel holding the wheel with tucked pelvis and tight abs.\n2. Roll forward smoothly while keeping lower back neutral, then pull back."),
        ExerciseCatalogItem("plank", "Plank", "Core", listOf("Shoulders"), "Bodyweight", ExerciseType.DURATION, "1. Support body on forearms and toes in a straight line.\n2. Squeeze glutes, quads, and abs while breathing steadily."),
        ExerciseCatalogItem("side_plank", "Side Plank", "Core", listOf("Shoulders"), "Bodyweight", ExerciseType.DURATION, "1. Stack feet and prop torso on one forearm keeping hips high."),
        ExerciseCatalogItem("pallof_press", "Cable Core Pallof Press", "Core", listOf(), "Cable", ExerciseType.WEIGHT_REPS, "1. Stand sideways to a cable at chest height.\n2. Press handle straight forward resisting rotational pull."),
        ExerciseCatalogItem("russian_twist", "Russian Twist (Weighted)", "Core", listOf(), "Kettlebell", ExerciseType.WEIGHT_REPS, "1. Lean back slightly with braced core and rotate ribcage side to side."),
        ExerciseCatalogItem("bicycle_crunch", "Bicycle Crunch", "Core", listOf(), "Bodyweight", ExerciseType.BODYWEIGHT_REPS, "1. Alternate bringing opposite elbow and knee together while extending the other leg."),
        ExerciseCatalogItem("dead_bug", "Dead Bug", "Core", listOf(), "Bodyweight", ExerciseType.BODYWEIGHT_REPS, "1. Lie on back pressing lower back flat into floor.\n2. Slowly extend opposite arm and leg while maintaining core tension."),
        ExerciseCatalogItem("v_up", "V Up", "Core", listOf(), "Bodyweight", ExerciseType.BODYWEIGHT_REPS, "1. Lie flat and simultaneously lift straight legs and torso to touch toes."),

        // FOREARMS
        ExerciseCatalogItem("wrist_curl_barbell", "Seated Wrist Curl (Barbell)", "Forearms", listOf(), "Barbell", ExerciseType.WEIGHT_REPS, "1. Rest forearms on thighs or bench with palms up.\n2. Curl wrists through full flexion and lower slowly."),
        ExerciseCatalogItem("reverse_curl_barbell", "Reverse Curl (Barbell)", "Forearms", listOf("Biceps"), "Barbell", ExerciseType.WEIGHT_REPS, "1. Hold barbell with an overhand pronated grip.\n2. Curl smoothly to shoulder height targeting brachioradialis."),
        ExerciseCatalogItem("farmers_walk", "Farmers Walk", "Forearms", listOf("Back", "Core"), "Dumbbell", ExerciseType.DISTANCE_DURATION, "1. Pick up heavy dumbbells, stand tall with shoulders packed.\n2. Walk steadily with controlled steps."),

        // FULL BODY & CARDIO
        ExerciseCatalogItem("kettlebell_swing", "Kettlebell Swing", "Full Body", listOf("Glutes", "Hamstrings", "Core"), "Kettlebell", ExerciseType.WEIGHT_REPS, "1. Hinge at hips hiking the kettlebell between legs.\n2. Snap hips forward explosively floating the bell to chest height."),
        ExerciseCatalogItem("clean_and_press", "Clean and Press", "Full Body", listOf("Shoulders", "Quads", "Back"), "Barbell", ExerciseType.WEIGHT_REPS, "1. Pull bar explosively from floor to front rack.\n2. Brace core and press cleanly overhead."),
        ExerciseCatalogItem("burpee", "Burpee", "Full Body", listOf("Cardio", "Chest"), "Bodyweight", ExerciseType.BODYWEIGHT_REPS, "1. Squat down, kick feet back to plank, perform push-up, hop feet in, and jump up."),
        ExerciseCatalogItem("battle_ropes", "Battle Ropes", "Cardio", listOf("Shoulders", "Core"), "Other", ExerciseType.DURATION, "1. Adopt an athletic half-squat stance and create rapid alternating waves."),
        ExerciseCatalogItem("rowing_machine", "Rowing Machine", "Cardio", listOf("Back", "Quads"), "Machine", ExerciseType.DISTANCE_DURATION, "1. Drive with legs first, lean slightly back, and finish by pulling handle to lower ribs."),
        ExerciseCatalogItem("treadmill", "Treadmill", "Cardio", listOf("Calves", "Quads"), "Machine", ExerciseType.DISTANCE_DURATION, "1. Maintain smooth upright running or incline walking cadence."),
        ExerciseCatalogItem("stair_machine", "Stair Machine (Floors)", "Cardio", listOf("Glutes", "Quads", "Calves"), "Machine", ExerciseType.DURATION, "1. Climb steadily without leaning heavily on handrails."),
        ExerciseCatalogItem("jump_rope", "Jump Rope", "Cardio", listOf("Calves"), "Other", ExerciseType.DURATION, "1. Turn rope with wrists and bounce lightly on the balls of your feet."),
    )

    fun findBuiltIn(id: String): ExerciseCatalogItem? = builtInExercises.firstOrNull { it.id == id }

    private fun routineEx(
        exerciseId: String,
        setsCount: Int,
        targetWeightKg: Double,
        targetRepsMin: Long,
        targetRepsMax: Long = 0L,
        restSeconds: Long = 90L,
        warmupSets: Int = 0,
        supersetId: String = "",
        notes: String = "",
    ): RoutineExercise {
        val item = findBuiltIn(exerciseId)
        val useRange = targetRepsMax > targetRepsMin
        val sets = buildList {
            repeat(warmupSets) { wIdx ->
                val wWeight = if (targetWeightKg > 0.0) (targetWeightKg * (0.4 + wIdx * 0.2)).coerceAtLeast(20.0) else 0.0
                val wMin = if (wIdx == 0) 10L else 5L
                val wMax = if (wIdx == 0) 15L else 10L
                add(RoutineSet(SetType.WARMUP.name, wWeight, wMin, if (useRange) wMax else 0L, 0.0))
            }
            repeat(setsCount) {
                add(RoutineSet(SetType.NORMAL.name, targetWeightKg, targetRepsMin, targetRepsMax, 8.0))
            }
        }
        return RoutineExercise(
            exerciseId = exerciseId,
            exerciseName = item?.name ?: exerciseId,
            muscleGroup = item?.muscleGroup ?: "Chest",
            equipment = item?.equipment ?: "Barbell",
            notes = notes,
            restSeconds = restSeconds,
            supersetId = supersetId,
            useRepRange = useRange,
            sets = sets,
        )
    }

    /**
     * Builds a complete 6-Day Push / Pull / Legs (PPL) split modeled on Hevy's Monday–Saturday
     * routine style with Warm Ups, Rep Ranges, Rest Timers, and form notes — zero 4-routine cap!
     */
    fun buildDefaultSixDayPplRoutines(userId: String, folderId: String): List<Routine> = listOf(
        Routine(
            userId = userId,
            folderId = folderId,
            title = "Monday · Push A",
            notes = "Heavy horizontal pressing, upper chest, lateral delts & triceps.",
            dayTag = "Mon",
            sortOrder = 0L,
            exercises = listOf(
                routineEx(
                    "ex_warm_up", 1, 0.0, 300L, restSeconds = 0L,
                    notes = "Do a full-body warm-up consisting of dynamic exercises like leg swings, arm circles, jumping jacks, and high knees.",
                ),
                routineEx(
                    "bench_press_barbell", 3, 0.0, 6L, 10L, restSeconds = 150L, warmupSets = 2,
                    notes = "Control the bar on the way down and touch your lower chest. Pause briefly and press from a dead stop instead of bouncing the bar.",
                ),
                routineEx(
                    "incline_press_dumbbell", 3, 0.0, 10L, 12L, restSeconds = 120L,
                    notes = "Slowly lower the dumbbells as much as you can to feel a good stretch in your upper chest.",
                ),
                routineEx(
                    "cable_crossover", 3, 0.0, 12L, 15L, restSeconds = 105L,
                    notes = "Do reps slowly and bring your arms to the sides enough to feel a stretch in your chest muscles on each rep.",
                ),
                routineEx("ohp_dumbbell", 3, 0.0, 8L, 10L, restSeconds = 120L),
                routineEx(
                    "lateral_raise_db", 3, 0.0, 12L, 15L, restSeconds = 105L,
                    notes = "Keep the movement slow and controlled, avoid using momentum, especially as your shoulders start to burn.",
                ),
                routineEx(
                    "triceps_rope_pushdown", 3, 0.0, 15L, 20L, restSeconds = 90L,
                    notes = "Extend your arms fully on each rep and slowly bend them during the negative portion to keep tension on the triceps.",
                ),
                routineEx("overhead_triceps_cable", 3, 0.0, 12L, 15L, restSeconds = 90L),
            ),
        ),
        Routine(
            userId = userId,
            folderId = folderId,
            title = "Tuesday · Pull A",
            notes = "Back width, rows, traps, rear delts, and biceps.",
            dayTag = "Tue",
            sortOrder = 1L,
            exercises = listOf(
                routineEx("ex_warm_up", 1, 0.0, 300L, restSeconds = 0L),
                routineEx("bent_over_row_barbell", 3, 0.0, 6L, 10L, restSeconds = 150L, warmupSets = 1),
                routineEx("pull_up", 3, 0.0, 8L, 12L, restSeconds = 120L),
                routineEx("lat_pulldown_cable", 3, 0.0, 10L, 12L, restSeconds = 90L),
                routineEx("single_arm_row_db", 3, 0.0, 10L, 12L, restSeconds = 90L),
                routineEx("shrug_dumbbell", 3, 0.0, 12L, 15L, restSeconds = 75L),
                routineEx("barbell_curl", 3, 0.0, 8L, 12L, restSeconds = 75L),
                routineEx("hammer_curl_db", 3, 0.0, 10L, 14L, restSeconds = 60L),
            ),
        ),
        Routine(
            userId = userId,
            folderId = folderId,
            title = "Wednesday · Legs A",
            notes = "Barbell squat progression, quad volume, hamstrings & calves.",
            dayTag = "Wed",
            sortOrder = 2L,
            exercises = listOf(
                routineEx("ex_warm_up", 1, 0.0, 300L, restSeconds = 0L),
                routineEx("leg_extension_machine", 3, 0.0, 12L, 15L, restSeconds = 75L),
                routineEx("squat_barbell", 3, 0.0, 6L, 10L, restSeconds = 180L, warmupSets = 2),
                routineEx("leg_press_machine", 3, 0.0, 10L, 12L, restSeconds = 120L),
                routineEx("lying_leg_curl", 3, 0.0, 10L, 12L, restSeconds = 90L),
                routineEx("rdl_barbell", 3, 0.0, 8L, 10L, restSeconds = 120L),
                routineEx("standing_calf_raise", 4, 0.0, 12L, 15L, restSeconds = 60L),
            ),
        ),
        Routine(
            userId = userId,
            folderId = folderId,
            title = "Thursday · Push B",
            notes = "Overhead press priority, lateral & rear delts, upper chest & triceps.",
            dayTag = "Thu",
            sortOrder = 3L,
            exercises = listOf(
                routineEx("ex_warm_up", 1, 0.0, 300L, restSeconds = 0L),
                routineEx("ohp_barbell", 3, 0.0, 6L, 10L, restSeconds = 150L, warmupSets = 2),
                routineEx("lateral_raise_cable", 3, 0.0, 12L, 15L, restSeconds = 90L),
                routineEx("rear_delt_fly_machine", 3, 0.0, 12L, 15L, restSeconds = 75L),
                routineEx("incline_chest_press_machine", 3, 0.0, 8L, 12L, restSeconds = 120L),
                routineEx("pec_deck_machine", 3, 0.0, 12L, 15L, restSeconds = 75L),
                routineEx("skullcrusher_ez", 3, 0.0, 10L, 12L, restSeconds = 90L),
            ),
        ),
        Routine(
            userId = userId,
            folderId = folderId,
            title = "Friday · Pull B",
            notes = "Heavy hinge, rowing thickness, face pulls, and strict bicep isolation.",
            dayTag = "Fri",
            sortOrder = 4L,
            exercises = listOf(
                routineEx("ex_warm_up", 1, 0.0, 300L, restSeconds = 0L),
                routineEx("deadlift_barbell", 3, 0.0, 5L, 8L, restSeconds = 180L, warmupSets = 2),
                routineEx("t_bar_row", 3, 0.0, 8L, 10L, restSeconds = 120L),
                routineEx("seated_cable_row", 3, 0.0, 10L, 12L, restSeconds = 90L),
                routineEx("face_pull", 3, 0.0, 15L, 20L, restSeconds = 60L),
                routineEx("incline_db_curl", 3, 0.0, 10L, 12L, restSeconds = 60L),
                routineEx("preacher_curl", 3, 0.0, 10L, 12L, restSeconds = 60L),
            ),
        ),
        Routine(
            userId = userId,
            folderId = folderId,
            title = "Saturday · Legs B",
            notes = "Posterior chain, hack squat, glutes, hamstrings, calves & core.",
            dayTag = "Sat",
            sortOrder = 5L,
            exercises = listOf(
                routineEx("ex_warm_up", 1, 0.0, 300L, restSeconds = 0L),
                routineEx("rdl_dumbbell", 3, 0.0, 8L, 12L, restSeconds = 120L, warmupSets = 1),
                routineEx("hack_squat_machine", 3, 0.0, 8L, 12L, restSeconds = 120L),
                routineEx("hip_thrust_barbell", 3, 0.0, 8L, 12L, restSeconds = 120L),
                routineEx("seated_leg_curl", 3, 0.0, 10L, 12L, restSeconds = 75L),
                routineEx("seated_calf_raise", 4, 0.0, 12L, 15L, restSeconds = 60L),
                routineEx("cable_crunch", 3, 0.0, 12L, 15L, restSeconds = 60L),
            ),
        ),
    )
}
