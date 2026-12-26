package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HevyBlue

/**
 * Step 13 (recording 01:11): "Can we send you emails?"
 */
@Composable
fun StepEmailOptIn(
    onAccept: () -> Unit,
    onDecline: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Crisp Hevy blue outline envelope matching 01:11
            Canvas(modifier = Modifier.size(80.dp)) {
                val u = size.minDimension / 100f
                drawRoundRect(
                    color = HevyBlue,
                    topLeft = Offset(10f * u, 22f * u),
                    size = Size(80f * u, 56f * u),
                    cornerRadius = CornerRadius(6f * u, 6f * u),
                    style = Stroke(width = 4.5f * u, join = StrokeJoin.Round),
                )
                val flap = Path().apply {
                    moveTo(12f * u, 25f * u)
                    lineTo(50f * u, 55f * u)
                    lineTo(88f * u, 25f * u)
                }
                drawPath(
                    flap,
                    color = HevyBlue,
                    style = Stroke(width = 4.5f * u, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = "Can we send you emails?",
                color = Color.White,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "No spam, promise. We hate it too",
                color = Color(0xFF9EA3AE),
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(26.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                listOf(
                    "Tips for getting the most out of IronLog",
                    "New feature announcements",
                    "Promotional offers",
                    "Opt out anytime",
                ).forEach { benefit ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = benefit,
                            color = Color.White,
                            fontSize = 15.sp,
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Button(
                onClick = onAccept,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = HevyBlue, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("onboarding_emails_sure_button"),
            ) {
                Text("Sure!", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
            Surface(
                color = Color(0xFF1A1D24),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onDecline() },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("No, thanks", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

/**
 * Step 14 (recording 01:12–01:13): "Find your friends working out with IronLog"
 */
@Composable
fun StepFindFriends(
    onSyncContacts: () -> Unit,
    onDecline: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 26.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Hevy blue outline person + magnifying glass matching 01:12
            Canvas(modifier = Modifier.size(84.dp)) {
                val u = size.minDimension / 100f
                val stroke = Stroke(width = 4.2f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
                // Head circle
                drawCircle(
                    color = HevyBlue,
                    radius = 16f * u,
                    center = Offset(44f * u, 28f * u),
                    style = stroke,
                )
                // Shoulders arc
                drawArc(
                    color = HevyBlue,
                    startAngle = 195f,
                    sweepAngle = 125f,
                    useCenter = false,
                    topLeft = Offset(14f * u, 54f * u),
                    size = Size(58f * u, 42f * u),
                    style = stroke,
                )
                // Magnifying glass circle on bottom-right
                drawCircle(
                    color = HevyBlue,
                    radius = 12f * u,
                    center = Offset(66f * u, 68f * u),
                    style = stroke,
                )
                drawLine(
                    color = HevyBlue,
                    start = Offset(75f * u, 77f * u),
                    end = Offset(86f * u, 88f * u),
                    strokeWidth = 4.5f * u,
                    cap = StrokeCap.Round,
                )
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = "Find your friends working out with IronLog",
                color = Color.White,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Get inspired and stay motivated by connecting with our community!",
                color = Color(0xFF9EA3AE),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Button(
                onClick = onSyncContacts,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = HevyBlue, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("onboarding_contacts_sync_button"),
            ) {
                Text("Sync my contacts", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
            Surface(
                color = Color(0xFF1A1D24),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onDecline() },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("No, thanks", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

/**
 * Step 15 (recording 01:14): "How did you hear about IronLog?"
 */
@Composable
fun StepHowHeard(
    selectedSource: String,
    onSelectSource: (String) -> Unit,
    onSkip: () -> Unit,
    onContinue: () -> Unit,
) {
    val sources = listOf(
        "Strava",
        "Google Search or Web Article",
        "Friends or Family",
        "Influencer",
        "Instagram",
        "App Store",
        "ChatGPT or AI Search",
        "TikTok",
        "YouTube",
        "Other",
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.End,
        ) {
            Text(
                text = "Skip",
                color = HevyBlue,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clickable { onSkip() }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "How did you hear about IronLog?",
                color = Color.White,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(4.dp))
            sources.forEach { source ->
                val isSelected = selectedSource == source
                Surface(
                    color = Color(0xFF14161B),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) HevyBlue else Color(0xFF23262E),
                            shape = RoundedCornerShape(10.dp),
                        )
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectSource(source) },
                ) {
                    Text(
                        text = source,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Button(
                onClick = onContinue,
                enabled = selectedSource.isNotEmpty(),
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
                    .testTag("onboarding_heard_continue_button"),
            ) {
                Text("Continue", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
