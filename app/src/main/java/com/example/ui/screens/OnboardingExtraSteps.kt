package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HevyBlue

/**
 * Onboarding invite step — honestly invites friends via Android share sheet
 * without uploading or requesting access to phone contacts.
 */
@Composable
fun StepFindFriends(
    onContinue: () -> Unit,
) {
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 26.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Canvas(modifier = Modifier.size(84.dp)) {
                val u = size.minDimension / 100f
                val stroke = Stroke(width = 4.2f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
                drawCircle(
                    color = HevyBlue,
                    radius = 16f * u,
                    center = Offset(44f * u, 28f * u),
                    style = stroke,
                )
                drawArc(
                    color = HevyBlue,
                    startAngle = 195f,
                    sweepAngle = 125f,
                    useCenter = false,
                    topLeft = Offset(14f * u, 54f * u),
                    size = Size(58f * u, 42f * u),
                    style = stroke,
                )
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
                text = "Train with your friends",
                color = Color.White,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Your workouts stay private — IronLog doesn't access or upload your phone contacts. Share an invite anytime to compare your personal records with friends.",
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
                onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "I'm tracking my workouts and PRs on IronLog — join me and let's compare lifts!",
                        )
                    }
                    runCatching {
                        context.startActivity(Intent.createChooser(shareIntent, "Invite a Friend"))
                    }
                    onContinue()
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = HevyBlue, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("onboarding_invite_friend_button"),
            ) {
                Text("Invite a Friend", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
            Surface(
                color = Color(0xFF1A1D24),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onContinue() },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("Skip for now", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
