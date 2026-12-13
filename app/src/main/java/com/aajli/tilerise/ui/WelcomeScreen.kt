// Tilerise — © 2026 AAJLI Abdallah <ingenieur.aajli@gmail.com> · github.com/aajli-Abdallah · aajli.com · All rights reserved.
package com.aajli.tilerise.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aajli.tilerise.R
import kotlinx.coroutines.delay

// The pixel "A" (initial of AAJLI Abdallah) from the app icon, built from rising tiles.
private val PIXEL_A = listOf("..X..", ".X.X.", ".XXX.", "X...X", "X...X")
private val RAMP = listOf(Color(0xFFFFB300), Color(0xFFFFCA28), Color(0xFFFFD54F), Color(0xFFFFE082), Color(0xFFFFF3C4))

/** App name in two tones: "Tile" + "rise". */
@Composable
fun BrandTitle(name: String, fontSize: Int, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(color = c.onSurface)) { append(name.take(4)) }
            withStyle(SpanStyle(color = c.primary)) { append(name.drop(4)) }
        },
        modifier = modifier,
        fontSize = fontSize.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = (-0.5).sp
    )
}

@Composable
fun WelcomeScreen(onStart: () -> Unit) {
    Column(
        Modifier.fillMaxSize().artBackground().systemBarsPadding().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(Modifier.height(1.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                var k = 0
                PIXEL_A.forEachIndexed { r, row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { ch ->
                            if (ch == 'X') {
                                PixelTile(RAMP[r], k * 90L)
                                k++
                            } else {
                                Spacer(Modifier.size(40.dp))
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(28.dp))
            BrandTitle(stringResource(R.string.app_name), 44)
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(R.string.welcome_tagline),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(16.dp))
            Text(
                stringResource(R.string.welcome_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Button(
                onClick = onStart,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().height(58.dp)
            ) { Text(stringResource(R.string.welcome_play), fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            Spacer(Modifier.height(12.dp))
            Text(
                stringResource(R.string.copyright),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PixelTile(color: Color, delayMs: Long) {
    val a = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(delayMs)
        a.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 250f))
    }
    val shape = RoundedCornerShape(9.dp)
    Box(
        Modifier
            .size(40.dp)
            .graphicsLayer {
                alpha = a.value.coerceIn(0f, 1f)
                translationY = (1f - a.value) * -90.dp.toPx()
                val sc = 0.6f + 0.4f * a.value
                scaleX = sc
                scaleY = sc
            }
            .shadow(3.dp, shape)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(lerp(color, Color.White, 0.25f), color)))
    )
}
