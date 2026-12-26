package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.data.firebase.onGoogleSignInClicked
import com.example.ui.components.HevyExerciseAvatar
import com.example.ui.components.HevyIcons
import com.example.ui.theme.HevyBlue
import com.example.ui.theme.PrGold
import com.example.ui.theme.SetCompletedGreen
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay

private enum class AuthSubView {
    WELCOME,
    SIGN_UP_EMAIL,
    LOG_IN,
}

/**
 * Hevy-exact Welcome / Sign Up / Log In screen matching recording 00:00–00:09:
 * - Full-bleed gym lifestyle backdrop fading smoothly into pure black
 * - Top centered horizontal dumbbell logo + bold IRONLOG wordmark
 * - Interactive 4-slide floating phone preview carousel (Social Feed, Log Workout, Progress, Routines)
 * - White "Sign up with Google" button (real Jetpack Credential Manager)
 * - White "Sign up with Email" button
 * - "Already have account? Log in" footer
 */
@Composable
fun AuthScreen(
    onStartOnboarding: (suggestedName: String) -> Unit,
    onLoginCompletedDirect: (suggestedName: String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var subView by remember { mutableStateOf(AuthSubView.WELCOME) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    when (subView) {
        AuthSubView.WELCOME -> {
            HevyWelcomeLanding(
                isLoading = isLoading,
                errorMessage = errorMessage,
                onSignUpWithGoogle = {
                    errorMessage = null
                    isLoading = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isLoading = false
                            val suggested = Firebase.auth.currentUser?.displayName
                                ?.lowercase()
                                ?.replace(Regex("[^a-z0-9_]"), "")
                                .orEmpty()
                            onStartOnboarding(suggested)
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isLoading = false
                        },
                    )
                },
                onSignUpWithEmail = {
                    errorMessage = null
                    subView = AuthSubView.SIGN_UP_EMAIL
                },
                onOpenLogin = {
                    errorMessage = null
                    subView = AuthSubView.LOG_IN
                },
            )
        }

        AuthSubView.SIGN_UP_EMAIL -> {
            BackHandler { subView = AuthSubView.WELCOME }
            HevyEmailAuthScreen(
                isSignUp = true,
                isLoading = isLoading,
                errorMessage = errorMessage,
                onBack = {
                    errorMessage = null
                    subView = AuthSubView.WELCOME
                },
                onGoogleClick = {
                    errorMessage = null
                    isLoading = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isLoading = false
                            val suggested = Firebase.auth.currentUser?.displayName
                                ?.lowercase()
                                ?.replace(Regex("[^a-z0-9_]"), "")
                                .orEmpty()
                            onStartOnboarding(suggested)
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = { isLoading = false },
                    )
                },
                onSubmitEmail = { email, _ ->
                    errorMessage = null
                    val suggested = email.substringBefore("@")
                        .lowercase()
                        .replace(Regex("[^a-z0-9_]"), "")
                    onStartOnboarding(suggested)
                },
                onContinueWithoutAccount = { onStartOnboarding("") },
            )
        }

        AuthSubView.LOG_IN -> {
            BackHandler { subView = AuthSubView.WELCOME }
            HevyEmailAuthScreen(
                isSignUp = false,
                isLoading = isLoading,
                errorMessage = errorMessage,
                onBack = {
                    errorMessage = null
                    subView = AuthSubView.WELCOME
                },
                onGoogleClick = {
                    errorMessage = null
                    isLoading = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isLoading = false
                            val suggested = Firebase.auth.currentUser?.displayName
                                ?.lowercase()
                                ?.replace(Regex("[^a-z0-9_]"), "")
                                .orEmpty()
                            onStartOnboarding(suggested)
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = { isLoading = false },
                    )
                },
                onSubmitEmail = { email, _ ->
                    errorMessage = null
                    val suggested = email.substringBefore("@")
                        .lowercase()
                        .replace(Regex("[^a-z0-9_]"), "")
                    onStartOnboarding(suggested)
                },
                onContinueWithoutAccount = { onLoginCompletedDirect("") },
            )
        }
    }
}

@Composable
private fun HevyWelcomeLanding(
    isLoading: Boolean,
    errorMessage: String?,
    onSignUpWithGoogle: () -> Unit,
    onSignUpWithEmail: () -> Unit,
    onOpenLogin: () -> Unit,
) {
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 4 })

    LaunchedEffect(pagerState) {
        while (true) {
            delay(4200L)
            if (!pagerState.isScrollInProgress) {
                val next = (pagerState.currentPage + 1) % 4
                pagerState.animateScrollToPage(next)
            }
        }
    }

    val captions = listOf(
        "Connect with athletes who share your goals.",
        "Log your workouts easily, all in one place.",
        "Track your strength and smash personal records.",
        "Build unlimited routines with pro tools included.",
    )

    val bgResForPage = when (pagerState.currentPage) {
        0, 2 -> R.drawable.img_login_bg_social_1798272457671
        else -> R.drawable.img_login_bg_lift_1798272458471
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        // Full-bleed crossfading gym photography background on upper 72%
        Crossfade(
            targetState = bgResForPage,
            animationSpec = tween(550),
            label = "login_bg_fade",
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxSize(0.76f)
                .align(Alignment.TopCenter),
        ) { drawableRes ->
            val previewPainter = if (LocalInspectionMode.current) painterResource(drawableRes) else null
            AsyncImage(
                model = drawableRes,
                contentDescription = null,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Top subtle scrim + deep bottom fade into pure black (matches recording 00:00 & 00:09)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.42f),
                        0.20f to Color.Black.copy(alpha = 0.14f),
                        0.55f to Color.Black.copy(alpha = 0.45f),
                        0.68f to Color.Black.copy(alpha = 0.94f),
                        0.76f to Color.Black,
                        1.0f to Color.Black,
                    )
                ),
        )

        // Foreground Content Stack
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(bottom = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Centered Brand Lockup (Hevy dumbbell glyph + bold tracked wordmark)
            Row(
                modifier = Modifier.padding(top = 12.dp, bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                Icon(
                    imageVector = HevyIcons.WorkoutTab,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(30.dp),
                )
                Text(
                    text = "IRONLOG",
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.4.sp,
                )
            }

            // Floating Phone Mockup Carousel
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) { page ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 42.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    HevyFloatingPhoneFrame(
                        modifier = Modifier
                            .widthIn(max = 276.dp)
                            .fillMaxWidth()
                            .aspectRatio(0.54f),
                    ) {
                        when (page) {
                            0 -> PhoneSlideSocialFeed()
                            1 -> PhoneSlideLogWorkout()
                            2 -> PhoneSlideProgressGraph()
                            else -> PhoneSlideRoutinesPro()
                        }
                    }
                }
            }

            // Caption + 4 Carousel Dots
            Column(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = captions[pagerState.currentPage],
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(4) { idx ->
                        val active = idx == pagerState.currentPage
                        Box(
                            modifier = Modifier
                                .size(if (active) 7.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) HevyBlue else Color(0xFF4A4D54)
                                ),
                        )
                    }
                }
            }

            // Error notice if Google Sign-In failed (e.g., emulator without Google account)
            if (errorMessage != null) {
                Surface(
                    color = Color(0xFF28161A),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .widthIn(max = 460.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 10.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = errorMessage,
                            color = Color(0xFFFF8A8A),
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "Tap Sign up with Email below to continue setup",
                            color = HevyBlue,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clickable { onSignUpWithEmail() }
                                .padding(vertical = 4.dp),
                        )
                    }
                }
            }

            // Bottom Hevy Auth Buttons ("Sign up with Google" / "Sign up with Email" / "Already have account? Log in")
            Column(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // White "Sign up with Google" button
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = !isLoading) { onSignUpWithGoogle() }
                        .testTag("google_sign_in_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                    ) {
                        GoogleGLogo(
                            size = 21.dp,
                            modifier = Modifier.align(Alignment.CenterStart),
                        )
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .size(20.dp)
                                    .align(Alignment.Center),
                                color = Color(0xFF1A1C1E),
                                strokeWidth = 2.2.dp,
                            )
                        } else {
                            Text(
                                text = "Sign up with Google",
                                color = Color(0xFF141518),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.align(Alignment.Center),
                            )
                        }
                    }
                }

                // White "Sign up with Email" button
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = !isLoading) { onSignUpWithEmail() }
                        .testTag("email_sign_up_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Email,
                            contentDescription = null,
                            tint = Color(0xFF141518),
                            modifier = Modifier
                                .size(22.dp)
                                .align(Alignment.CenterStart),
                        )
                        Text(
                            text = "Sign up with Email",
                            color = Color(0xFF141518),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.align(Alignment.Center),
                        )
                    }
                }

                // Footer: "Already have account? Log in"
                Row(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .clickable { onOpenLogin() }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("auth_login_link"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Already have account? ",
                        color = Color.White,
                        fontSize = 14.sp,
                    )
                    Text(
                        text = "Log in",
                        color = HevyBlue,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun HevyFloatingPhoneFrame(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(32.dp))
            .background(Color(0xFF1E2024))
            .border(4.dp, Color(0xFF2E3138), RoundedCornerShape(32.dp))
            .padding(6.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(26.dp))
                .background(Color.White),
        ) {
            content()
        }
    }
}

/** Slide 1 Mockup: Exact Hevy Home Social Feed (matches recording 00:00) */
@Composable
private fun PhoneSlideSocialFeed() {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_login_feed_card_1798272458915)
    } else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
    ) {
        // Mini top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Home", color = Color(0xFF141518), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Search, null, tint = Color(0xFF141518), modifier = Modifier.size(14.dp))
                Icon(Icons.Filled.NotificationsNone, null, tint = Color(0xFF141518), modifier = Modifier.size(14.dp))
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFECEEF2))

        // Post header
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2A3242)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("DL", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text("Davidlifts", color = Color(0xFF141518), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    Text("2 hours ago", color = Color(0xFF7B808A), fontSize = 8.sp)
                }
            }

            Text("Push Day", color = Color(0xFF141518), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(
                "Training complete! Now the best part — rest, food, and a good stretch.",
                color = Color(0xFF3E434D),
                fontSize = 8.5.sp,
                lineHeight = 11.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                Column {
                    Text("Time", color = Color(0xFF7B808A), fontSize = 7.5.sp)
                    Text("1h 20min", color = Color(0xFF141518), fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold)
                }
                Column {
                    Text("Volume", color = Color(0xFF7B808A), fontSize = 7.5.sp)
                    Text("16,560 kg", color = Color(0xFF141518), fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            // Post photo
            AsyncImage(
                model = R.drawable.img_login_feed_card_1798272458915,
                contentDescription = "Workout post photo",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp)),
            )

            // Likes & comments row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Filled.ThumbUp, null, tint = HevyBlue, modifier = Modifier.size(11.dp))
                        Text("83", color = Color(0xFF141518), fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Outlined.ChatBubbleOutline, null, tint = Color(0xFF4B5058), modifier = Modifier.size(11.dp))
                        Text("36", color = Color(0xFF141518), fontSize = 9.sp)
                    }
                }
                Icon(Icons.Filled.Share, null, tint = Color(0xFF4B5058), modifier = Modifier.size(11.dp))
            }
            Text("Liked by Emilyfit and 82 others", color = Color(0xFF7B808A), fontSize = 7.5.sp)
        }

        // Mini bottom nav bar
        HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFECEEF2))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            MiniPhoneTab(Icons.Filled.Home, "Home", active = true)
            MiniPhoneTab(HevyIcons.WorkoutTab, "Workout", active = false)
            MiniPhoneTab(Icons.Outlined.Person, "Profile", active = false)
        }
    }
}

/** Slide 2 Mockup: Exact Hevy Log Workout screen (matches recording 00:09) */
@Composable
private fun PhoneSlideLogWorkout() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Log Workout", color = Color(0xFF141518), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Filled.Timer, null, tint = Color(0xFF4B5058), modifier = Modifier.size(14.dp))
                Surface(color = HevyBlue, shape = RoundedCornerShape(6.dp)) {
                    Text(
                        "Finish",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
        }

        // Stats row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            MiniStatCol("Duration", "1h 50min", HevyBlue)
            MiniStatCol("Volume", "16 560 kg", Color(0xFF141518))
            MiniStatCol("Sets", "3", Color(0xFF141518))
        }
        HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFECEEF2))

        // Exercise title + avatar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            HevyExerciseAvatar(
                muscleGroup = "Chest",
                equipment = "Dumbbell",
                size = 24.dp,
                exerciseName = "Incline Bench Press (Dumbbell)",
            )
            Text(
                "Incline Bench Press (Dumbbell)",
                color = HevyBlue,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text("Add Notes Here...", color = Color(0xFF9EA3AE), fontSize = 8.sp)
        Text("Rest Timer: 1min 30s", color = HevyBlue, fontSize = 8.5.sp, fontWeight = FontWeight.Medium)

        // Set table
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("SET", color = Color(0xFF8C919C), fontSize = 7.sp, modifier = Modifier.width(20.dp))
            Text("PREVIOUS", color = Color(0xFF8C919C), fontSize = 7.sp, modifier = Modifier.weight(1f))
            Text("KG", color = Color(0xFF8C919C), fontSize = 7.sp, modifier = Modifier.width(28.dp), textAlign = TextAlign.Center)
            Text("REPS", color = Color(0xFF8C919C), fontSize = 7.sp, modifier = Modifier.width(28.dp), textAlign = TextAlign.Center)
            Text("✓", color = Color(0xFF8C919C), fontSize = 7.sp, modifier = Modifier.width(18.dp), textAlign = TextAlign.Center)
        }

        val rows = listOf(
            Triple("1", "28kg × 16", true),
            Triple("2", "32kg × 16", false),
            Triple("3", "32kg × 16", false),
            Triple("4", "36kg × 16", false),
        )
        rows.forEachIndexed { idx, (setNum, prev, done) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (done) SetCompletedGreen.copy(alpha = 0.2f) else Color.Transparent, RoundedCornerShape(4.dp))
                    .padding(vertical = 4.dp, horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(setNum, color = Color(0xFF141518), fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(20.dp))
                Text(prev, color = Color(0xFF6B707B), fontSize = 8.sp, modifier = Modifier.weight(1f))
                Text(
                    if (idx == 0) "28" else if (idx == 3) "36" else "32",
                    color = Color(0xFF141518),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.width(28.dp),
                    textAlign = TextAlign.Center,
                )
                Text(
                    if (idx == 0) "20" else if (idx == 3) "12" else "16",
                    color = Color(0xFF141518),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.width(28.dp),
                    textAlign = TextAlign.Center,
                )
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (done) SetCompletedGreen else Color(0xFFE5E7EC)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(11.dp))
                }
            }
        }

        Spacer(Modifier.weight(1f))

        Surface(color = Color(0xFFF1F2F6), shape = RoundedCornerShape(6.dp), modifier = Modifier.fillMaxWidth()) {
            Text(
                "+ Add Set",
                color = Color(0xFF141518),
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 6.dp),
            )
        }
        Surface(color = HevyBlue, shape = RoundedCornerShape(6.dp), modifier = Modifier.fillMaxWidth()) {
            Text(
                "Add Exercise",
                color = Color.White,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 7.dp),
            )
        }
    }
}

/** Slide 3 Mockup: Strength Progression Chart */
@Composable
private fun PhoneSlideProgressGraph() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HevyExerciseAvatar(
                muscleGroup = "Chest",
                equipment = "Barbell",
                size = 28.dp,
                exerciseName = "Bench Press (Barbell)",
            )
            Column {
                Text("Bench Press (Barbell)", color = Color(0xFF141518), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text("100 kg · New PR", color = HevyBlue, fontSize = 8.5.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
        ) {
            val pts = listOf(0.18f, 0.30f, 0.28f, 0.45f, 0.56f, 0.52f, 0.72f, 0.88f)
            val path = Path()
            pts.forEachIndexed { idx, v ->
                val x = size.width * (idx.toFloat() / (pts.size - 1))
                val y = size.height * (1f - v)
                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, color = HevyBlue, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
            pts.forEachIndexed { idx, v ->
                val x = size.width * (idx.toFloat() / (pts.size - 1))
                val y = size.height * (1f - v)
                drawCircle(color = HevyBlue, radius = 3.5.dp.toPx(), center = Offset(x, y))
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Surface(color = HevyBlue, shape = RoundedCornerShape(12.dp)) {
                Text("Heaviest Weight", color = Color.White, fontSize = 7.5.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
            }
            Surface(color = Color(0xFFF1F2F6), shape = RoundedCornerShape(12.dp)) {
                Text("One Rep Max", color = Color(0xFF3E434D), fontSize = 7.5.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
            }
        }

        HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFECEEF2))
        Text("Personal Records", color = Color(0xFF141518), fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Heaviest Weight", color = Color(0xFF6B707B), fontSize = 8.5.sp)
            Text("100 kg", color = HevyBlue, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Best 1RM", color = Color(0xFF6B707B), fontSize = 8.5.sp)
            Text("116.7 kg", color = HevyBlue, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
        }
    }
}

/** Slide 4 Mockup: Unlimited Routines + PRO Unlocked */
@Composable
private fun PhoneSlideRoutinesPro() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Workout", color = Color(0xFF141518), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Surface(color = PrGold, shape = RoundedCornerShape(8.dp)) {
                Text(
                    "PRO",
                    color = Color.Black,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
        }

        listOf(
            "Monday · Push A" to "Bench Press, Incline DB Press, Cable Fly...",
            "Tuesday · Pull A" to "Bent Over Row, Pull Up, Lat Pulldown...",
            "Wednesday · Legs A" to "Squat, Leg Press, Lying Leg Curl...",
        ).forEach { (title, ex) ->
            Surface(
                color = Color(0xFFF6F7FA),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(title, color = Color(0xFF141518), fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                    Text(ex, color = Color(0xFF7B808A), fontSize = 7.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Surface(color = HevyBlue, shape = RoundedCornerShape(5.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Start Routine",
                            color = Color.White,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniPhoneTab(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, active: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = if (active) HevyBlue else Color(0xFF7B808A), modifier = Modifier.size(13.dp))
        Text(label, color = if (active) HevyBlue else Color(0xFF7B808A), fontSize = 7.sp)
    }
}

@Composable
private fun MiniStatCol(label: String, value: String, valueColor: Color) {
    Column {
        Text(label, color = Color(0xFF8C919C), fontSize = 7.sp)
        Text(value, color = valueColor, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** Crisp Google 4-color "G" mark drawn in Canvas (zero external asset needed) */
@Composable
fun GoogleGLogo(
    size: Dp = 20.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = this.size.minDimension * 0.21f
        val inset = stroke / 2f
        val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
        val topLeft = Offset(inset, inset)
        // Red top-left arc
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 215f,
            sweepAngle = 105f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke),
        )
        // Yellow left arc
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 140f,
            sweepAngle = 78f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke),
        )
        // Green bottom arc
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 35f,
            sweepAngle = 108f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke),
        )
        // Blue right arc + crossbar
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -10f,
            sweepAngle = 55f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke),
        )
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(this.size.width * 0.52f, this.size.height * 0.50f),
            end = Offset(this.size.width - inset * 0.4f, this.size.height * 0.50f),
            strokeWidth = stroke,
            cap = StrokeCap.Butt,
        )
    }
}

/** Dark Hevy-styled Email Sign Up / Log In screen */
@Composable
private fun HevyEmailAuthScreen(
    isSignUp: Boolean,
    isLoading: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onGoogleClick: () -> Unit,
    onSubmitEmail: (email: String, password: String) -> Unit,
    onContinueWithoutAccount: () -> Unit,
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val canSubmit = email.trim().contains("@") && password.length >= 6 && !isLoading

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .padding(horizontal = 20.dp),
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                    )
                }
                Text(
                    text = if (isSignUp) "Sign up with Email" else "Log in",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.size(48.dp))
            }

            Spacer(Modifier.height(18.dp))

            // Quick Google option on Log In screen
            if (!isSignUp) {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = !isLoading) { onGoogleClick() },
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                    ) {
                        GoogleGLogo(size = 20.dp, modifier = Modifier.align(Alignment.CenterStart))
                        Text(
                            text = "Continue with Google",
                            color = Color(0xFF141518),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.align(Alignment.Center),
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFF262930))
                    Text("or", color = Color(0xFF8C919C), style = MaterialTheme.typography.bodySmall)
                    HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFF262930))
                }
            }

            Text("Email", color = Color(0xFFB4B8C2), style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                placeholder = { Text("you@example.com", color = Color(0xFF5D616B)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = HevyBlue,
                    unfocusedBorderColor = Color(0xFF2A2D35),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color(0xFF121418),
                    unfocusedContainerColor = Color(0xFF121418),
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(14.dp))
            Text("Password", color = Color(0xFFB4B8C2), style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = { Text("At least 6 characters", color = Color(0xFF5D616B)) },
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                            tint = Color(0xFF8C919C),
                        )
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = HevyBlue,
                    unfocusedBorderColor = Color(0xFF2A2D35),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color(0xFF121418),
                    unfocusedContainerColor = Color(0xFF121418),
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            if (errorMessage != null) {
                Spacer(Modifier.height(10.dp))
                Text(errorMessage, color = Color(0xFFFF6B6B), style = MaterialTheme.typography.bodySmall)
            }

            Spacer(Modifier.height(22.dp))
            Button(
                onClick = { onSubmitEmail(email.trim(), password) },
                enabled = canSubmit,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = HevyBlue,
                    contentColor = Color.White,
                    disabledContainerColor = Color(0xFF4A4D54),
                    disabledContentColor = Color(0xFF9EA3AE),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.2.dp,
                    )
                } else {
                    Text(
                        text = if (isSignUp) "Continue" else "Log in",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // Non-blocking offline/guest option
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (isSignUp) "Continue offline setup" else "Continue without signing in",
                    color = Color(0xFF8C919C),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .clickable { onContinueWithoutAccount() }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
        }
    }
}
