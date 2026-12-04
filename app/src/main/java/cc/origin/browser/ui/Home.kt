package cc.origin.browser.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cc.origin.browser.BuildConfig
import kotlin.math.min

@Composable
fun LedgerHome(
    weekTotal: Long,
    sessionBlocked: Int,
    onOpen: (String) -> Unit,
    onLedger: () -> Unit,
    onExtensions: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val keyboard = LocalSoftwareKeyboardController.current
    val submit: () -> Unit = {
        val q = query.trim()
        if (q.isNotBlank()) {
            onOpen(q)
            query = ""
            keyboard?.hide()
        }
    }
    val statusInsets = WindowInsets.statusBars.asPaddingValues()
    val navInsets = WindowInsets.navigationBars.asPaddingValues()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(OriginColors.Void),
    ) {
        AmbientBackdrop(Modifier.fillMaxSize())

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = statusInsets.calculateTopPadding() + 16.dp, bottom = navInsets.calculateBottomPadding() + 24.dp),
        ) {
            HeaderRow(onExtensions = onExtensions, modifier = Modifier.padding(horizontal = 20.dp))

            Spacer(Modifier.height(28.dp))

            HeroBlock(
                weekTotal = weekTotal,
                sessionBlocked = sessionBlocked,
                onLedger = onLedger,
                modifier = Modifier.padding(horizontal = 20.dp),
            )

            Spacer(Modifier.height(22.dp))

            CommandBar(
                value = query,
                onValueChange = { query = it },
                onSubmit = submit,
                modifier = Modifier.padding(horizontal = 20.dp),
            )

            Spacer(Modifier.height(24.dp))

            SectionHeader(
                label = "QUICK PATHS",
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Spacer(Modifier.height(12.dp))
            QuickPaths(onOpen = onOpen)

            Spacer(Modifier.height(24.dp))

            SectionHeader(
                label = "TRUST SIGNALS",
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Spacer(Modifier.height(12.dp))
            TrustSignals(modifier = Modifier.padding(horizontal = 20.dp))

            Spacer(Modifier.height(20.dp))

            ExtensionsTeaser(onExtensions = onExtensions, modifier = Modifier.padding(horizontal = 20.dp))

            Spacer(Modifier.height(28.dp))

            Footer(modifier = Modifier.padding(horizontal = 20.dp))
        }
    }
}

@Composable
private fun AmbientBackdrop(modifier: Modifier = Modifier) {
    val t by rememberInfiniteTransition(label = "bg").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(12000, easing = LinearEasing), RepeatMode.Reverse),
        label = "bgshift",
    )
    Canvas(modifier) {
        drawRect(
            brush = Brush.verticalGradient(
                listOf(OriginColors.Void, OriginColors.Deep, OriginColors.Void),
            ),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(OriginColors.Lime.copy(alpha = 0.10f + t * 0.04f), Color.Transparent),
                center = Offset(size.width * 0.82f, size.height * 0.18f),
                radius = size.minDimension * 0.55f,
            ),
            radius = size.minDimension * 0.55f,
            center = Offset(size.width * 0.82f, size.height * 0.18f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(OriginColors.Moss.copy(alpha = 0.08f), Color.Transparent),
                center = Offset(size.width * 0.15f, size.height * 0.55f),
                radius = size.minDimension * 0.45f,
            ),
            radius = size.minDimension * 0.45f,
            center = Offset(size.width * 0.15f, size.height * 0.55f),
        )
    }
}

@Composable
private fun HeaderRow(onExtensions: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Surface(
            shape = CircleShape,
            color = OriginColors.Surface,
            border = BorderStroke(1.dp, OriginColors.Line),
        ) {
            Row(
                Modifier.padding(start = 8.dp, end = 14.dp, top = 7.dp, bottom = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OrbitMark(Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    "ORIGIN",
                    color = OriginColors.Ivory,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.6.sp,
                )
            }
        }
        Spacer(Modifier.weight(1f))
        PressableSurface(
            onClick = onExtensions,
            shape = CircleShape,
            color = OriginColors.Surface,
            border = BorderStroke(1.dp, OriginColors.Line),
        ) {
            Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                PuzzleGlyph(Modifier.size(20.dp), tint = OriginColors.Muted, accent = OriginColors.Lime)
            }
        }
    }
}

@Composable
private fun HeroBlock(
    weekTotal: Long,
    sessionBlocked: Int,
    onLedger: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Tag("PRIVATE BY DEFAULT", color = OriginColors.Moss)
        Spacer(Modifier.height(14.dp))
        Text(
            text = buildAnnotatedString {
                append("Browse\n")
                withStyle(SpanStyle(color = OriginColors.Lime, fontStyle = FontStyle.Italic)) {
                    append("without")
                }
                append("\na trace.")
            },
            style = MaterialTheme.typography.displayLarge,
            color = OriginColors.Ivory,
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = "A real browser engine with strict protections, local ledger, and no account. Quietly powerful.",
            style = MaterialTheme.typography.bodyMedium,
            color = OriginColors.Muted,
        )
        Spacer(Modifier.height(22.dp))
        LedgerHeroCard(weekTotal = weekTotal, sessionBlocked = sessionBlocked, onClick = onLedger)
    }
}

@Composable
private fun LedgerHeroCard(weekTotal: Long, sessionBlocked: Int, onClick: () -> Unit) {
    PressableSurface(
        onClick = onClick,
        shape = RoundedCornerShape(30.dp),
        color = OriginColors.Surface.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, OriginColors.Line),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box {
            Canvas(Modifier.matchParentSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(OriginColors.Lime.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.3f),
                        radius = size.width * 0.45f,
                    ),
                    radius = size.width * 0.45f,
                    center = Offset(size.width * 0.85f, size.height * 0.3f),
                )
            }
            Row(
                Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TrustPulse(weekTotal = weekTotal, modifier = Modifier.size(112.dp))
                Spacer(Modifier.width(18.dp))
                Column(Modifier.weight(1f)) {
                    SectionLabel("PRIVACY LEDGER")
                    Spacer(Modifier.height(6.dp))
                    AnimatedCount(
                        target = weekTotal,
                        style = TextStyle(
                            fontFamily = GoogleSans,
                            fontSize = 38.sp,
                            lineHeight = 38.sp,
                            color = OriginColors.Ivory,
                        ),
                    )
                    Text("trackers denied this week", color = OriginColors.Muted, fontSize = 11.sp)
                    if (sessionBlocked > 0) {
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = OriginColors.Lime.copy(alpha = 0.12f),
                        ) {
                            Text(
                                "+${formatCount(sessionBlocked)} this session",
                                color = OriginColors.Lime,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Tap to inspect details →", color = OriginColors.Moss, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
private fun AnimatedCount(target: Long, style: TextStyle) {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(target) {
        anim.animateTo(target.toFloat(), animationSpec = tween(700, easing = FastOutSlowInEasing))
    }
    Text(formatCount(anim.value.toLong()), style = style)
}

@Composable
private fun TrustPulse(weekTotal: Long, modifier: Modifier = Modifier) {
    val t by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing)),
        label = "spin",
    )
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val s = min(size.width, size.height)
            val c = Offset(size.width / 2f, size.height / 2f)
            val r = s / 2f - 4.dp.toPx()
            drawCircle(OriginColors.Line.copy(alpha = 0.7f), r, c, style = Stroke(1.dp.toPx()))
            drawArc(
                color = OriginColors.Lime,
                startAngle = t,
                sweepAngle = 84f,
                useCenter = false,
                topLeft = Offset(c.x - r, c.y - r),
                size = Size(r * 2, r * 2),
                style = Stroke(3.dp.toPx(), cap = StrokeCap.Round),
            )
            drawArc(
                color = OriginColors.Copper.copy(alpha = 0.7f),
                startAngle = -t * 0.7f + 120f,
                sweepAngle = 36f,
                useCenter = false,
                topLeft = Offset(c.x - r * 0.78f, c.y - r * 0.78f),
                size = Size(r * 1.56f, r * 1.56f),
                style = Stroke(2.dp.toPx(), cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            ShieldGlyph(Modifier.size(24.dp), tint = OriginColors.Lime)
            Spacer(Modifier.height(6.dp))
            Text(
                "PROTECTED",
                color = OriginColors.Moss,
                fontSize = 8.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.8.sp,
            )
        }
    }
}

@Composable
private fun CommandBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val keyboard = LocalSoftwareKeyboardController.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = OriginColors.SurfaceHigh,
        border = BorderStroke(1.dp, OriginColors.Line),
        shadowElevation = 0.dp,
    ) {
        Row(
            Modifier.padding(start = 18.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.Search, null, tint = OriginColors.Moss, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(fontFamily = GoogleSans, fontSize = 14.sp, color = OriginColors.Ivory),
                cursorBrush = SolidColor(OriginColors.Lime),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { onSubmit(); keyboard?.hide() }),
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty()) {
                            Text("Search or enter address", color = OriginColors.Muted, fontSize = 14.sp)
                        }
                        inner()
                    }
                },
            )
            Spacer(Modifier.width(8.dp))
            PressableSurface(
                onClick = { onSubmit(); keyboard?.hide() },
                shape = CircleShape,
                color = OriginColors.Lime,
            ) {
                Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, "Go", tint = OriginColors.Deep, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

private data class QuickPath(val label: String, val host: String, val mono: String, val url: String, val tint: Color)

@Composable
private fun QuickPaths(onOpen: (String) -> Unit) {
    val paths = listOf(
        QuickPath("Wikipedia", "wikipedia.org", "W", "https://wikipedia.org", OriginColors.Lime),
        QuickPath("DuckDuckGo", "duckduckgo.com", "D", "https://duckduckgo.com", OriginColors.Copper),
        QuickPath("Hacker News", "news.ycombinator.com", "HN", "https://news.ycombinator.com", OriginColors.Moss),
        QuickPath("Archive", "archive.org", "A", "https://archive.org", OriginColors.Lime),
        QuickPath("Mastodon", "mastodon.social", "M", "https://mastodon.social", OriginColors.Copper),
    )
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(paths, key = { it.url }) { p ->
            PressableSurface(
                onClick = { onOpen(p.url) },
                shape = RoundedCornerShape(22.dp),
                color = OriginColors.Surface,
                border = BorderStroke(1.dp, OriginColors.Line),
                modifier = Modifier.width(132.dp).height(118.dp),
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    Box(
                        Modifier.size(34.dp).clip(CircleShape).background(p.tint.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(p.mono, color = p.tint, fontFamily = GoogleSans, fontSize = 15.sp)
                    }
                    Column {
                        Text(p.label, color = OriginColors.Ivory, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(p.host, color = OriginColors.Muted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun TrustSignals(modifier: Modifier = Modifier) {
    val signals = listOf(
        Triple("Strict ETP", "Trackers, miners, fingerprinters blocked", OriginColors.Lime),
        Triple("HTTPS-only", "Insecure connections refused", OriginColors.Moss),
        Triple("Local ledger", "Counts stay on this device", OriginColors.Copper),
    )
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        signals.forEach { (title, body, tint) ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = OriginColors.Surface.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, OriginColors.Line.copy(alpha = 0.8f)),
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(8.dp).clip(CircleShape).background(tint)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(title, color = OriginColors.Ivory, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(body, color = OriginColors.Muted, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ExtensionsTeaser(onExtensions: () -> Unit, modifier: Modifier = Modifier) {
    PressableSurface(
        onClick = onExtensions,
        shape = RoundedCornerShape(24.dp),
        color = OriginColors.Surface,
        border = BorderStroke(1.dp, OriginColors.Line),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(OriginColors.Lime.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                PuzzleGlyph(Modifier.size(24.dp), tint = OriginColors.Lime, accent = OriginColors.Copper)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("Extensions", color = OriginColors.Ivory, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text("Open WebExtensions, guarded by policy", color = OriginColors.Muted, fontSize = 11.sp)
            }
            Tag("v0.1", color = OriginColors.Copper)
        }
    }
}

@Composable
private fun Footer(modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            "Origin ${BuildConfig.VERSION_NAME} · Gecko 161",
            color = OriginColors.Muted,
            fontSize = 10.sp,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            "No telemetry · No account · No app store lock-in",
            color = OriginColors.Moss,
            fontSize = 10.sp,
        )
    }
}

@Composable
fun SectionHeader(label: String, modifier: Modifier = Modifier) {
    Text(
        text = label,
        color = OriginColors.Moss,
        fontSize = 9.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 2.sp,
        modifier = modifier,
    )
}

/** A surface with subtle press scaling for tactile feedback. */
@Composable
fun PressableSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(16.dp),
    color: Color = OriginColors.Surface,
    border: BorderStroke? = null,
    content: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = tween(120),
        label = "press-scale",
    )
    Surface(
        onClick = onClick,
        modifier = modifier.scale(scale),
        shape = shape,
        color = color,
        border = border,
        interactionSource = interaction,
        content = { content() },
    )
}
