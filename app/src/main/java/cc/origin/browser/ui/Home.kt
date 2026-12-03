package cc.origin.browser.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
        if (query.isNotBlank()) {
            onOpen(query)
            query = ""
            keyboard?.hide()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(OriginColors.Void, OriginColors.Deep)))
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp),
    ) {
        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OrbitMark(Modifier.size(26.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                text = "ORIGIN",
                color = OriginColors.Ivory,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 3.sp,
            )
            Spacer(Modifier.weight(1f))
            Tag("ALPHA")
        }

        Spacer(Modifier.height(30.dp))

        Text(
            text = buildAnnotatedString {
                append("Nothing follows\nyou ")
                withStyle(SpanStyle(color = OriginColors.Lime, fontStyle = FontStyle.Italic)) {
                    append("here.")
                }
            },
            style = MaterialTheme.typography.displayLarge,
            color = OriginColors.Ivory,
        )

        Spacer(Modifier.height(14.dp))

        Text(
            text = "A quieter way through the web. Gecko inside, strict protections on, " +
                "no account, no telemetry — ever.",
            color = OriginColors.Muted,
            fontSize = 13.sp,
            lineHeight = 20.sp,
        )

        Spacer(Modifier.height(24.dp))

        SearchField(
            value = query,
            onValueChange = { query = it },
            onSubmit = submit,
        )

        Spacer(Modifier.height(18.dp))

        TrustCard(
            weekTotal = weekTotal,
            sessionBlocked = sessionBlocked,
            onLedger = onLedger,
        )

        Spacer(Modifier.height(20.dp))

        QuickTiles(onOpen = onOpen)

        Spacer(Modifier.height(12.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onExtensions),
            shape = RoundedCornerShape(18.dp),
            color = OriginColors.Surface,
            border = BorderStroke(1.dp, OriginColors.Line),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 15.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PuzzleGlyph(Modifier.size(26.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Extensions Hub",
                        color = OriginColors.Ivory,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "AMO · Origin Collection · Sideload",
                        color = OriginColors.Muted,
                        fontSize = 10.sp,
                    )
                }
                Tag("v0.1", OriginColors.Copper)
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = OriginColors.Muted,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        Spacer(Modifier.height(28.dp))

        Text(
            text = "Origin ${BuildConfig.VERSION_NAME} · Gecko 161",
            color = OriginColors.Muted,
            fontSize = 9.5.sp,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "No telemetry · No account · No Google Play",
            color = OriginColors.Moss,
            fontSize = 9.5.sp,
        )

        Spacer(Modifier.height(22.dp))
    }
}

@Composable
private fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    val keyboard = LocalSoftwareKeyboardController.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(18.dp),
        color = OriginColors.Surface,
        border = BorderStroke(1.dp, OriginColors.Line),
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = OriginColors.Moss,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(10.dp))
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = Sora,
                    fontSize = 13.sp,
                    color = OriginColors.Ivory,
                ),
                cursorBrush = SolidColor(OriginColors.Lime),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Go,
                ),
                keyboardActions = KeyboardActions(onGo = { onSubmit() }),
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty()) {
                            Text(
                                text = "Search privately or enter address",
                                color = OriginColors.Muted,
                                fontSize = 13.sp,
                            )
                        }
                        inner()
                    }
                },
            )
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(OriginColors.Lime)
                    .clickable {
                        onSubmit()
                        keyboard?.hide()
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.ArrowForward,
                    contentDescription = "Open",
                    tint = OriginColors.Deep,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun TrustCard(
    weekTotal: Long,
    sessionBlocked: Int,
    onLedger: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onLedger),
        shape = RoundedCornerShape(22.dp),
        color = OriginColors.Surface,
        border = BorderStroke(1.dp, OriginColors.Line),
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TrustPulse(weekTotal, Modifier.size(102.dp))
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    SectionLabel("PRIVACY LEDGER")
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = formatCount(weekTotal),
                        color = OriginColors.Ivory,
                        fontFamily = Instrument,
                        fontSize = 31.sp,
                        lineHeight = 33.sp,
                    )
                    Text(
                        text = "trackers denied this week",
                        color = OriginColors.Muted,
                        fontSize = 10.5.sp,
                    )
                    if (sessionBlocked > 0) {
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "+${formatCount(sessionBlocked)} this session",
                            color = OriginColors.Lime,
                            fontSize = 10.sp,
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Chip("Strict ETP")
                Chip("HTTPS only")
                Chip("DoH first")
            }
        }
    }
}

@Composable
private fun TrustPulse(count: Long, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "pulse")
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(18_000, easing = LinearEasing)),
        label = "spin",
    )

    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val s = min(size.width, size.height)
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = s / 2f - 3.dp.toPx()

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(OriginColors.Lime.copy(alpha = 0.16f), Color.Transparent),
                    center = center,
                    radius = s / 2f,
                ),
                radius = s / 2f,
                center = center,
            )
            drawCircle(
                color = OriginColors.Line,
                radius = radius,
                center = center,
                style = Stroke(1.dp.toPx()),
            )
            drawArc(
                color = OriginColors.Lime,
                startAngle = spin,
                sweepAngle = 68f,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2f, radius * 2f),
                style = Stroke(2.4.dp.toPx(), cap = StrokeCap.Round),
            )
            drawArc(
                color = OriginColors.Moss.copy(alpha = 0.7f),
                startAngle = -spin * 1.35f,
                sweepAngle = 36f,
                useCenter = false,
                topLeft = Offset(center.x - radius * 0.86f, center.y - radius * 0.86f),
                size = Size(radius * 1.72f, radius * 1.72f),
                style = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = formatCount(count),
                color = OriginColors.Ivory,
                fontFamily = Instrument,
                fontSize = 28.sp,
                lineHeight = 30.sp,
            )
            Text(
                text = "DENIED",
                color = OriginColors.Moss,
                fontSize = 8.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.8.sp,
            )
        }
    }
}

private data class Tile(
    val label: String,
    val host: String,
    val monogram: String,
    val url: String,
    val tint: Color,
)

@Composable
private fun QuickTiles(onOpen: (String) -> Unit) {
    val tiles = listOf(
        Tile("Wikipedia", "wikipedia.org", "W", "https://wikipedia.org", OriginColors.Lime),
        Tile("DuckDuckGo", "duckduckgo.com", "D", "https://duckduckgo.com", OriginColors.Copper),
        Tile("Hacker News", "news.ycombinator.com", "HN", "https://news.ycombinator.com", OriginColors.Moss),
        Tile("Internet Archive", "archive.org", "IA", "https://archive.org", OriginColors.Lime),
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            tiles.take(2).forEach { tile ->
                QuickTile(tile, Modifier.weight(1f), onOpen)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            tiles.drop(2).forEach { tile ->
                QuickTile(tile, Modifier.weight(1f), onOpen)
            }
        }
    }
}

@Composable
private fun QuickTile(tile: Tile, modifier: Modifier, onOpen: (String) -> Unit) {
    Surface(
        modifier = modifier
            .height(82.dp)
            .clickable { onOpen(tile.url) },
        shape = RoundedCornerShape(16.dp),
        color = OriginColors.Surface,
        border = BorderStroke(1.dp, OriginColors.Line),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(tile.tint.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = tile.monogram,
                    color = tile.tint,
                    fontFamily = Instrument,
                    fontSize = 13.sp,
                )
            }
            Column {
                Text(
                    text = tile.label,
                    color = OriginColors.Ivory,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = tile.host,
                    color = OriginColors.Muted,
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
