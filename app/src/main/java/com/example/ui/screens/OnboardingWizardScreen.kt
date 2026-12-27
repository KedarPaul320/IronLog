package com.example.ui.screens

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Transgender
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.health.connect.client.PermissionController
import com.example.data.health.HealthConnectAvailability
import com.example.data.health.HealthConnectManager
import com.example.data.model.MeasurementUnit
import com.example.data.model.WeightUnit
import com.example.ui.components.HevyExerciseAvatar
import com.example.ui.theme.FailureCrimson
import com.example.ui.theme.HevyBlue
import com.example.ui.theme.SetCompletedGreen
import com.example.ui.theme.WarmupAmber
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class OnboardingResult(
    val username: String,
    val weightUnit: WeightUnit,
    val measurementUnit: MeasurementUnit,
    val initialWeightKg: Double,
    val heightCm: Double,
    val gender: String,
    val goal: String,
    val experience: String,
    val guidedPreference: Boolean,
)

private enum class OnboardingStep {
    USERNAME,
    CONSENT,
    UNITS,
    HEALTH_CONNECT,
    GENDER,
    BIRTHDAY,
    WEIGHT,
    HEIGHT,
    GOAL,
    EXPERIENCE,
    GUIDED,
    EMAIL_OPT_IN,
    FIND_FRIENDS,
    HOW_HEARD,
    WELCOME_TOUR,
}

/**
 * Full 13-step Hevy onboarding wizard faithfully matching recording 00:10–01:17.
 */
@Composable
fun OnboardingWizardScreen(
    initialSuggestedUsername: String = "",
    onBackToWelcome: () -> Unit,
    onFinishOnboarding: (OnboardingResult) -> Unit,
) {
    val context = LocalContext.current
    var step by remember { mutableStateOf(OnboardingStep.USERNAME) }

    // Collected user inputs across steps
    var username by remember { mutableStateOf(initialSuggestedUsername.take(24)) }
    var healthDataConsent by remember { mutableStateOf(false) }
    var helpMeasureConsent by remember { mutableStateOf(false) }
    var useKg by remember { mutableStateOf(true) }
    var useKm by remember { mutableStateOf(true) }
    var useCm by remember { mutableStateOf(true) }
    var gender by remember { mutableStateOf("") }

    var birthDayIndex by remember { mutableIntStateOf(12) } // 13th
    var birthMonthIndex by remember { mutableIntStateOf(4) } // May
    var birthYearIndex by remember { mutableIntStateOf(60) } // 2005

    var weightKg by remember { mutableFloatStateOf(72.0f) }
    var heightInCmMode by remember { mutableStateOf(false) } // Feet & Inches default like recording
    var heightFtIndex by remember { mutableIntStateOf(2) } // 5 ft (3..7)
    var heightInIndex by remember { mutableIntStateOf(11) } // 11 in
    var heightCmIndex by remember { mutableIntStateOf(50) } // 180 cm (130..220)

    var topGoal by remember { mutableStateOf("") }
    var experience by remember { mutableStateOf("") }
    var wantsGuided by remember { mutableStateOf<Boolean?>(null) }
    var referralSource by remember { mutableStateOf("") }

    fun finishAll() {
        val computedHeightCm = if (heightInCmMode) {
            (130 + heightCmIndex).toDouble()
        } else {
            val totalInches = (3 + heightFtIndex) * 12 + heightInIndex
            totalInches * 2.54
        }
        onFinishOnboarding(
            OnboardingResult(
                username = username.trim().ifBlank { "Athlete" },
                weightUnit = if (useKg) WeightUnit.KG else WeightUnit.LBS,
                measurementUnit = if (useCm) MeasurementUnit.CM else MeasurementUnit.IN,
                initialWeightKg = weightKg.toDouble(),
                heightCm = computedHeightCm,
                gender = gender.ifBlank { "Unspecified" },
                goal = topGoal.ifBlank { "Build Muscle" },
                experience = experience.ifBlank { "Intermediate" },
                guidedPreference = wantsGuided == true,
            )
        )
    }

    fun goBack() {
        val all = OnboardingStep.entries
        val idx = all.indexOf(step)
        if (idx <= 0) onBackToWelcome() else step = all[idx - 1]
    }

    BackHandler { goBack() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize(),
        ) {
            when (step) {
                OnboardingStep.USERNAME -> StepUsername(
                    username = username,
                    onUsernameChange = { username = it },
                    onBack = { goBack() },
                    onContinue = { step = OnboardingStep.CONSENT },
                )

                OnboardingStep.CONSENT -> StepConsent(
                    healthDataConsent = healthDataConsent,
                    helpMeasureConsent = helpMeasureConsent,
                    onToggleHealthData = { healthDataConsent = it },
                    onToggleHelpMeasure = { helpMeasureConsent = it },
                    onContinue = { step = OnboardingStep.UNITS },
                )

                OnboardingStep.UNITS -> StepUnits(
                    useKg = useKg,
                    useKm = useKm,
                    useCm = useCm,
                    onSelectKg = { useKg = it },
                    onSelectKm = { useKm = it },
                    onSelectCm = { useCm = it },
                    onContinue = { step = OnboardingStep.HEALTH_CONNECT },
                )

                OnboardingStep.HEALTH_CONNECT -> {
                    val hcAvailability = remember(context) {
                        HealthConnectManager.getAvailability(context)
                    }
                    val requestPermissionsLauncher = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        rememberLauncherForActivityResult(
                            contract = PermissionController.createRequestPermissionResultContract(),
                        ) { _ ->
                            step = OnboardingStep.GENDER
                        }
                    } else {
                        null
                    }
                    StepHealthConnect(
                        onEnable = {
                            when (hcAvailability) {
                                HealthConnectAvailability.AVAILABLE -> {
                                    val launcher = requestPermissionsLauncher
                                    if (launcher != null) {
                                        runCatching {
                                            launcher.launch(HealthConnectManager.REQUIRED_PERMISSIONS)
                                        }.onFailure {
                                            HealthConnectManager.openHealthConnectSettings(context)
                                            step = OnboardingStep.GENDER
                                        }
                                    } else {
                                        step = OnboardingStep.GENDER
                                    }
                                }
                                HealthConnectAvailability.UPDATE_REQUIRED -> {
                                    HealthConnectManager.openPlayStoreForHealthConnect(context)
                                    step = OnboardingStep.GENDER
                                }
                                HealthConnectAvailability.UNAVAILABLE -> {
                                    step = OnboardingStep.GENDER
                                }
                            }
                        },
                        onNotNow = { step = OnboardingStep.GENDER },
                    )
                }

                OnboardingStep.GENDER -> StepGender(
                    selected = gender,
                    onSelect = { gender = it },
                    onBack = { goBack() },
                    onContinue = { step = OnboardingStep.BIRTHDAY },
                )

                OnboardingStep.BIRTHDAY -> StepBirthday(
                    dayIndex = birthDayIndex,
                    monthIndex = birthMonthIndex,
                    yearIndex = birthYearIndex,
                    onDayChange = { birthDayIndex = it },
                    onMonthChange = { birthMonthIndex = it },
                    onYearChange = { birthYearIndex = it },
                    onBack = { goBack() },
                    onContinue = { step = OnboardingStep.WEIGHT },
                )

                OnboardingStep.WEIGHT -> StepWeight(
                    useKg = useKg,
                    weightKg = weightKg,
                    onToggleUnit = { useKg = it },
                    onWeightKgChange = { weightKg = it },
                    onBack = { goBack() },
                    onContinue = { step = OnboardingStep.HEIGHT },
                )

                OnboardingStep.HEIGHT -> StepHeight(
                    inCmMode = heightInCmMode,
                    ftIndex = heightFtIndex,
                    inIndex = heightInIndex,
                    cmIndex = heightCmIndex,
                    onToggleCmMode = { heightInCmMode = it },
                    onFtChange = { heightFtIndex = it },
                    onInChange = { heightInIndex = it },
                    onCmChange = { heightCmIndex = it },
                    onBack = { goBack() },
                    onContinue = { step = OnboardingStep.GOAL },
                )

                OnboardingStep.GOAL -> StepGoal(
                    selected = topGoal,
                    onSelect = { topGoal = it },
                    onBack = { goBack() },
                    onContinue = { step = OnboardingStep.EXPERIENCE },
                )

                OnboardingStep.EXPERIENCE -> StepExperience(
                    selected = experience,
                    onSelect = { experience = it },
                    onBack = { goBack() },
                    onContinue = { step = OnboardingStep.GUIDED },
                )

                OnboardingStep.GUIDED -> StepGuided(
                    wantsGuided = wantsGuided,
                    onSelect = { wantsGuided = it },
                    onBack = { goBack() },
                    onSkip = { step = OnboardingStep.EMAIL_OPT_IN },
                    onContinue = { step = OnboardingStep.EMAIL_OPT_IN },
                )

                OnboardingStep.EMAIL_OPT_IN -> StepEmailOptIn(
                    onAccept = { step = OnboardingStep.FIND_FRIENDS },
                    onDecline = { step = OnboardingStep.FIND_FRIENDS },
                )

                OnboardingStep.FIND_FRIENDS -> StepFindFriends(
                    onSyncContacts = { step = OnboardingStep.HOW_HEARD },
                    onDecline = { step = OnboardingStep.HOW_HEARD },
                )

                OnboardingStep.HOW_HEARD -> StepHowHeard(
                    selectedSource = referralSource,
                    onSelectSource = { referralSource = it },
                    onSkip = { step = OnboardingStep.WELCOME_TOUR },
                    onContinue = { step = OnboardingStep.WELCOME_TOUR },
                )

                OnboardingStep.WELCOME_TOUR -> StepWelcomeTour(
                    onComplete = { finishAll() },
                )
            }
        }
    }
}

@Composable
private fun OnboardingTopBar(
    title: String = "",
    showBack: Boolean = true,
    rightActionText: String? = null,
    showHelpIcon: Boolean = false,
    onBack: () -> Unit = {},
    onRightAction: () -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showBack) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
        } else {
            Spacer(Modifier.size(48.dp))
        }
        Text(
            text = title,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
        )
        when {
            rightActionText != null -> {
                Text(
                    text = rightActionText,
                    color = HevyBlue,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clickable { onRightAction() }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                )
            }

            showHelpIcon -> {
                IconButton(onClick = onRightAction) {
                    Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "Help", tint = Color(0xFFB4B8C2))
                }
            }

            else -> Spacer(Modifier.size(48.dp))
        }
    }
}

@Composable
private fun OnboardingContinueFooter(
    label: String = "Continue",
    enabled: Boolean = true,
    showPrivacyCaption: Boolean = false,
    secondaryLabel: String? = null,
    onSecondaryClick: (() -> Unit)? = null,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (showPrivacyCaption) {
            Text(
                text = "Your data is private and secure.",
                color = Color(0xFF8C919C),
                fontSize = 12.sp,
            )
        }
        Button(
            onClick = onClick,
            enabled = enabled,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = HevyBlue,
                contentColor = Color.White,
                disabledContainerColor = Color(0xFF3E424A),
                disabledContentColor = Color(0xFF8C919C),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("onboarding_continue_button"),
        ) {
            Text(label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
        if (secondaryLabel != null && onSecondaryClick != null) {
            Surface(
                color = Color(0xFF1A1D24),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onSecondaryClick() },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(secondaryLabel, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

/** Step 1: Username screen matching recording 00:10–00:21 */
@Composable
private fun StepUsername(
    username: String,
    onUsernameChange: (String) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit,
) {
    var checking by remember { mutableStateOf(false) }
    var isAvailable by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(username) {
        val clean = username.trim()
        if (clean.isEmpty()) {
            checking = false
            isAvailable = false
            errorMsg = null
            return@LaunchedEffect
        }
        checking = true
        errorMsg = null
        delay(260L)
        checking = false
        when {
            clean.length < 3 -> {
                isAvailable = false
                errorMsg = "Username must be at least 3 characters"
            }

            !clean.matches(Regex("^[a-zA-Z0-9_.-]+$")) -> {
                isAvailable = false
                errorMsg = "Use letters, numbers, dots, or underscores only"
            }

            clean.equals("admin", ignoreCase = true) || clean.equals("hevy", ignoreCase = true) -> {
                isAvailable = false
                errorMsg = "Username already exists"
            }

            else -> {
                isAvailable = true
                errorMsg = null
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OnboardingTopBar(title = "Sign up", showBack = true, showHelpIcon = true, onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Username", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (username.isEmpty()) {
                        Text("username", color = Color(0xFF5D616B), fontSize = 16.sp)
                    }
                    BasicTextField(
                        value = username,
                        onValueChange = { onUsernameChange(it.replace(" ", "")) },
                        singleLine = true,
                        textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                        cursorBrush = SolidColor(HevyBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_username_input"),
                    )
                }
                when {
                    checking -> CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = HevyBlue,
                        strokeWidth = 2.dp,
                    )

                    errorMsg != null -> Icon(
                        imageVector = Icons.Filled.Cancel,
                        contentDescription = "Unavailable",
                        tint = FailureCrimson,
                        modifier = Modifier.size(20.dp),
                    )

                    isAvailable -> Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Available",
                        tint = SetCompletedGreen,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            HorizontalDivider(thickness = 1.dp, color = Color(0xFF262930))

            if (errorMsg != null) {
                Text(errorMsg ?: "", color = FailureCrimson, fontSize = 13.sp)
            }

            Text(
                text = buildAnnotatedString {
                    append("By creating an account, I agree to IronLog's ")
                    withStyle(SpanStyle(textDecoration = TextDecoration.Underline, color = Color(0xFFD0D4DC))) {
                        append("Terms & Conditions")
                    }
                    append(" and ")
                    withStyle(SpanStyle(textDecoration = TextDecoration.Underline, color = Color(0xFFD0D4DC))) {
                        append("Privacy Policy")
                    }
                    append(".")
                },
                color = Color(0xFF9EA3AE),
                fontSize = 13.sp,
                lineHeight = 18.sp,
            )

            Spacer(Modifier.height(6.dp))

            Button(
                onClick = onContinue,
                enabled = isAvailable && !checking,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = HevyBlue,
                    contentColor = Color.White,
                    disabledContainerColor = Color(0xFF6B707B),
                    disabledContentColor = Color(0xFFC8CCD4),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("onboarding_username_continue"),
            ) {
                Text("Continue", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/** Step 2: Your Progress & Data consent screen matching recording 00:22–00:26 */
@Composable
private fun StepConsent(
    healthDataConsent: Boolean,
    helpMeasureConsent: Boolean,
    onToggleHealthData: (Boolean) -> Unit,
    onToggleHelpMeasure: (Boolean) -> Unit,
    onContinue: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                HevyProgressClipboardIcon()
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Your Progress & Data",
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "We need your consent for IronLog to process your health data.",
                    color = Color(0xFF9EA3AE),
                    fontSize = 14.sp,
                )
            }

            // Card 1: Health Data (Required)
            Surface(
                color = Color(0xFF0E1014),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF262930), RoundedCornerShape(12.dp))
                    .clickable { onToggleHealthData(!healthDataConsent) },
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Health Data", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Switch(
                            checked = healthDataConsent,
                            onCheckedChange = onToggleHealthData,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = HevyBlue,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = Color(0xFF3E424A),
                            ),
                            modifier = Modifier.testTag("onboarding_health_data_switch"),
                        )
                    }
                    Text(
                        text = "I agree to let IronLog process the health data I choose to share, such as calories, heart rate, body measurements, or workout logs.",
                        color = Color(0xFFB4B8C2),
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp,
                    )
                    Surface(
                        color = HevyBlue.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.border(1.dp, HevyBlue.copy(alpha = 0.5f), RoundedCornerShape(6.dp)),
                    ) {
                        Text(
                            text = "Required",
                            color = HevyBlue,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            // Card 2: Help us Measure
            Surface(
                color = Color(0xFF0E1014),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF262930), RoundedCornerShape(12.dp))
                    .clickable { onToggleHelpMeasure(!helpMeasureConsent) },
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Help us Measure", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Switch(
                            checked = helpMeasureConsent,
                            onCheckedChange = onToggleHelpMeasure,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = HevyBlue,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = Color(0xFF3E424A),
                            ),
                        )
                    }
                    Text(
                        text = "Help us improve workout features by sharing anonymous app performance metrics. You'll never see ads in IronLog.",
                        color = Color(0xFFB4B8C2),
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp,
                    )
                }
            }
        }

        OnboardingContinueFooter(
            enabled = healthDataConsent,
            onClick = onContinue,
        )
    }
}

/** Step 3: Select Units screen matching recording 00:27–00:30 */
@Composable
private fun StepUnits(
    useKg: Boolean,
    useKm: Boolean,
    useCm: Boolean,
    onSelectKg: (Boolean) -> Unit,
    onSelectKm: (Boolean) -> Unit,
    onSelectCm: (Boolean) -> Unit,
    onContinue: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text("Select Units", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Weight", color = Color(0xFF9EA3AE), fontSize = 13.sp)
                HevySegmentedToggle("kg", "lbs", isLeftSelected = useKg, onSelectLeft = onSelectKg)
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Distance", color = Color(0xFF9EA3AE), fontSize = 13.sp)
                HevySegmentedToggle("kilometers", "miles", isLeftSelected = useKm, onSelectLeft = onSelectKm)
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Body Measurements", color = Color(0xFF9EA3AE), fontSize = 13.sp)
                HevySegmentedToggle("cm", "in", isLeftSelected = useCm, onSelectLeft = onSelectCm)
            }
        }
        OnboardingContinueFooter(onClick = onContinue)
    }
}

/** Step 4: Health Connect screen matching recording 00:31–00:32 */
@Composable
private fun StepHealthConnect(
    onEnable: () -> Unit,
    onNotNow: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 28.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            HealthConnectBadgeCanvas()
            Text("Health Connect", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(
                text = "Enable permissions to Android Health Connect so IronLog can report data about your workouts and measurements.",
                color = Color(0xFF9EA3AE),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
            )
        }
        OnboardingContinueFooter(
            label = "Enable Health Connect",
            secondaryLabel = "Not Now",
            onSecondaryClick = onNotNow,
            onClick = onEnable,
        )
    }
}

/** Step 5: Gender selection matching recording 00:41–00:43 */
@Composable
private fun StepGender(
    selected: String,
    onSelect: (String) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        OnboardingTopBar(showBack = true, onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("What is your gender?", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            HevyRadioOptionCard("Male", icon = Icons.Filled.Male, selected = selected == "Male", onClick = { onSelect("Male") })
            HevyRadioOptionCard("Female", icon = Icons.Filled.Female, selected = selected == "Female", onClick = { onSelect("Female") })
            HevyRadioOptionCard("Other", icon = Icons.Filled.Transgender, selected = selected == "Other", onClick = { onSelect("Other") })
        }
        OnboardingContinueFooter(
            enabled = selected.isNotEmpty(),
            showPrivacyCaption = true,
            onClick = onContinue,
        )
    }
}

/** Step 6: Birthday 3-column wheel picker matching recording 00:44–00:53 */
@Composable
private fun StepBirthday(
    dayIndex: Int,
    monthIndex: Int,
    yearIndex: Int,
    onDayChange: (Int) -> Unit,
    onMonthChange: (Int) -> Unit,
    onYearChange: (Int) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit,
) {
    val days = remember { (1..31).map { it.toString() } }
    val months = remember { listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec") }
    val years = remember { (1945..2012).map { it.toString() } }

    Column(modifier = Modifier.fillMaxSize()) {
        OnboardingTopBar(showBack = true, onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Text("When is your birthday?", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                HevyOnboardingWheelPicker(days, dayIndex, onDayChange, modifier = Modifier.weight(1f))
                HevyOnboardingWheelPicker(months, monthIndex, onMonthChange, modifier = Modifier.weight(1f))
                HevyOnboardingWheelPicker(years, yearIndex, onYearChange, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.weight(1.2f))
        }
        OnboardingContinueFooter(showPrivacyCaption = true, onClick = onContinue)
    }
}

/** Step 7: Weight sliding ruler matching recording 00:54–00:55 */
@Composable
private fun StepWeight(
    useKg: Boolean,
    weightKg: Float,
    onToggleUnit: (Boolean) -> Unit,
    onWeightKgChange: (Float) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit,
) {
    val displayVal = if (useKg) weightKg else (weightKg * 2.20462f)
    Column(modifier = Modifier.fillMaxSize()) {
        OnboardingTopBar(showBack = true, onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Text("What is your weight?", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            HevySegmentedToggle("Kilograms", "Pounds", isLeftSelected = useKg, onSelectLeft = onToggleUnit)
            Spacer(Modifier.weight(0.9f))
            HevyWeightRulerPicker(
                valueDisplay = displayVal,
                minValue = if (useKg) 30f else 66f,
                maxValue = if (useKg) 220f else 485f,
                unitLabel = if (useKg) "kg" else "lbs",
                onValueChange = { nextDisplay ->
                    onWeightKgChange(if (useKg) nextDisplay else (nextDisplay / 2.20462f))
                },
            )
            Spacer(Modifier.weight(1.1f))
        }
        OnboardingContinueFooter(showPrivacyCaption = true, onClick = onContinue)
    }
}

/** Step 8: Height wheel picker matching recording 00:56–01:00 */
@Composable
private fun StepHeight(
    inCmMode: Boolean,
    ftIndex: Int,
    inIndex: Int,
    cmIndex: Int,
    onToggleCmMode: (Boolean) -> Unit,
    onFtChange: (Int) -> Unit,
    onInChange: (Int) -> Unit,
    onCmChange: (Int) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit,
) {
    val feet = remember { (3..7).map { "$it ft" } }
    val inches = remember { (0..11).map { "$it in" } }
    val cms = remember { (130..220).map { "$it cm" } }

    Column(modifier = Modifier.fillMaxSize()) {
        OnboardingTopBar(showBack = true, onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Text("What is your height?", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            HevySegmentedToggle("Centimeters", "Feet and Inches", isLeftSelected = inCmMode, onSelectLeft = onToggleCmMode)
            Spacer(Modifier.weight(1f))
            if (inCmMode) {
                HevyOnboardingWheelPicker(cms, cmIndex, onCmChange, modifier = Modifier.fillMaxWidth())
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    HevyOnboardingWheelPicker(feet, ftIndex, onFtChange, modifier = Modifier.weight(1f))
                    HevyOnboardingWheelPicker(inches, inIndex, onInChange, modifier = Modifier.weight(1f))
                }
            }
            Spacer(Modifier.weight(1.2f))
        }
        OnboardingContinueFooter(showPrivacyCaption = true, onClick = onContinue)
    }
}

/** Step 9: Top Goal matching recording 01:01–01:03 */
@Composable
private fun StepGoal(
    selected: String,
    onSelect: (String) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        OnboardingTopBar(showBack = true, onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("What is your top goal?", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            HevyRadioOptionCard("Build Muscle", icon = Icons.Filled.FitnessCenter, selected = selected == "Build Muscle", onClick = { onSelect("Build Muscle") })
            HevyRadioOptionCard("Gain Strength", icon = Icons.Filled.LocalFireDepartment, selected = selected == "Gain Strength", onClick = { onSelect("Gain Strength") })
            HevyRadioOptionCard("Fat Loss", icon = Icons.Filled.MonitorWeight, selected = selected == "Fat Loss", onClick = { onSelect("Fat Loss") })
        }
        OnboardingContinueFooter(enabled = selected.isNotEmpty(), onClick = onContinue)
    }
}

/** Step 10: Training Experience matching recording 01:04–01:05 */
@Composable
private fun StepExperience(
    selected: String,
    onSelect: (String) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        OnboardingTopBar(showBack = true, onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("How much training experience do you have?", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            HevyRadioOptionCard("Beginner", subtitle = "0-1 year", selected = selected == "Beginner", onClick = { onSelect("Beginner") })
            HevyRadioOptionCard("Intermediate", subtitle = "1-3 years", selected = selected == "Intermediate", onClick = { onSelect("Intermediate") })
            HevyRadioOptionCard("Advanced", subtitle = "3+ years", selected = selected == "Advanced", onClick = { onSelect("Advanced") })
        }
        OnboardingContinueFooter(enabled = selected.isNotEmpty(), onClick = onContinue)
    }
}

/** Step 11: Build your own vs Guided matching recording 01:06–01:08 */
@Composable
private fun StepGuided(
    wantsGuided: Boolean?,
    onSelect: (Boolean) -> Unit,
    onBack: () -> Unit,
    onSkip: () -> Unit,
    onContinue: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        OnboardingTopBar(showBack = true, rightActionText = "Skip", onBack = onBack, onRightAction = onSkip)
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                "Would you like to build your own workouts or be guided?",
                color = Color.White,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(4.dp))
            HevyRadioOptionCard(
                "I want to build my own workouts",
                selected = wantsGuided == false,
                onClick = { onSelect(false) },
            )
            HevyRadioOptionCard(
                "I want to be guided",
                selected = wantsGuided == true,
                onClick = { onSelect(true) },
            )
        }
        OnboardingContinueFooter(enabled = wantsGuided != null, onClick = onContinue)
    }
}

/** Step 15: 4-Page Welcome Tour matching recording 01:15–01:17 */
@Composable
private fun StepWelcomeTour(
    onComplete: () -> Unit,
) {
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 4 })
    val scope = rememberCoroutineScope()

    val slides = listOf(
        "Welcome to IronLog!" to "Easily log your workouts, tracking each set.",
        "Measure progress" to "Analyze your workout history with in-depth analytics.",
        "Join the community" to "Follow other athletes to stay motivated.",
        "You're all set!" to "Your 6-Day Push/Pull/Legs routines are ready to lift.",
    )

    Column(modifier = Modifier.fillMaxSize()) {
        OnboardingTopBar(showBack = false, rightActionText = "Skip", onRightAction = onComplete)

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) { page ->
            val (title, subtitle) = slides[page]
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text(subtitle, color = Color(0xFF9EA3AE), fontSize = 14.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(28.dp))

                // Dark sleek mockup preview card (matches 01:15–01:17)
                Surface(
                    color = Color(0xFF101216),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .border(1.5.dp, Color(0xFF282C34), RoundedCornerShape(22.dp)),
                ) {
                    when (page) {
                        0 -> TourCardBenchLog()
                        1 -> TourCardProgress()
                        2 -> TourCardCommunity()
                        else -> TourCardReady()
                    }
                }
            }
        }

        // 4 Indicator Dots
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(4) { idx ->
                val active = idx == pagerState.currentPage
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(if (active) 8.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (active) HevyBlue else Color(0xFF4A4D54)),
                )
            }
        }

        OnboardingContinueFooter(
            label = if (pagerState.currentPage < 3) "Continue" else "Start Training",
            onClick = {
                if (pagerState.currentPage < 3) {
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                } else {
                    onComplete()
                }
            },
        )
    }
}

@Composable
private fun TourCardBenchLog() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HevyExerciseAvatar("Chest", "Barbell", size = 36.dp, exerciseName = "Bench Press (Barbell)")
            Text("Bench Press (Barbell)", color = HevyBlue, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
        Text("Feeling stronger! Great session today", color = Color(0xFFD0D4DC), fontSize = 13.sp)
        Text("Rest Timer: 2min 30s", color = HevyBlue, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        listOf(
            Triple("W", "20  ×  10", WarmupAmber),
            Triple("1", "40  ×  8", Color.White),
            Triple("2", "40  ×  8", Color.White),
        ).forEach { (badge, valStr, badgeCol) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1A1D24), RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(badge, color = badgeCol, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(valStr, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(SetCompletedGreen),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

@Composable
private fun TourCardProgress() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HevyExerciseAvatar("Chest", "Barbell", size = 36.dp, exerciseName = "Bench Press (Barbell)")
            Column {
                Text("Bench Press (Barbell)", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text("60 kg · +31 kg progress", color = HevyBlue, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(color = HevyBlue, shape = RoundedCornerShape(16.dp)) {
                Text("Heaviest Weight", color = Color.White, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
            }
            Surface(color = Color(0xFF1D2027), shape = RoundedCornerShape(16.dp)) {
                Text("One Rep Max", color = Color(0xFFB4B8C2), fontSize = 12.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
            }
        }
    }
}

@Composable
private fun TourCardCommunity() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(Icons.Filled.People, null, tint = HevyBlue, modifier = Modifier.size(54.dp))
        Spacer(Modifier.height(12.dp))
        Text("Stay Consistent Together", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text("Track streaks, PRs, and monthly progress reports.", color = Color(0xFF9EA3AE), fontSize = 13.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun TourCardReady() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(SetCompletedGreen),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(36.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text("Ready to Lift!", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text("6-Day Push / Pull / Legs + Barbell Plate Calculator loaded.", color = Color(0xFF9EA3AE), fontSize = 13.sp, textAlign = TextAlign.Center)
    }
}
