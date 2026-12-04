package cc.origin.browser.ui

import android.graphics.Color as AndroidColor
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import cc.origin.browser.AppModel
import cc.origin.browser.BrowserEngine
import cc.origin.browser.Sheet
import cc.origin.browser.navigation.UrlResolver
import org.mozilla.geckoview.GeckoView

@Composable
fun BrowserScreen(model: AppModel) {
    val engine = model.engine ?: return
    val host = UrlResolver.displayHost(engine.url)
    val statusInsets = WindowInsets.statusBars.asPaddingValues()
    val navInsets = WindowInsets.navigationBars.asPaddingValues()

    Box(
        Modifier
            .fillMaxSize()
            .background(OriginColors.Void),
    ) {
        Column(Modifier.fillMaxSize()) {
            // Top chrome
            Surface(
                color = OriginColors.Void.copy(alpha = 0.96f),
                tonalElevation = 0.dp,
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            top = statusInsets.calculateTopPadding() + 8.dp,
                            start = 12.dp,
                            end = 12.dp,
                            bottom = 10.dp,
                        ),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AddressPill(
                            host = host,
                            loading = engine.loading,
                            blocked = engine.pageBlocked,
                            onClick = model::goHome,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(6.dp))
                        ChromeIcon(
                            onClick = { if (engine.loading) engine.stop() else engine.reload() },
                            label = if (engine.loading) "Stop" else "Reload",
                        ) {
                            Icon(
                                if (engine.loading) Icons.Rounded.Close else Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = OriginColors.Ivory,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        ChromeIcon(onClick = { model.sheet = Sheet.Menu }, label = "Menu") {
                            Icon(Icons.Rounded.MoreVert, null, tint = OriginColors.Ivory, modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    ProgressLine(
                        loading = engine.loading,
                        progress = engine.progress,
                        hasUrl = engine.url.isNotBlank(),
                    )
                }
            }

            // Page
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                    .background(OriginColors.Deep),
            ) {
                EngineView(engine)
                if (engine.loadFailed) {
                    LoadError(engine, onHome = model::goHome)
                }
            }

            // Bottom bar
            BottomBar(
                engine = engine,
                onHome = model::goHome,
                onExtensions = model::openExtensions,
                modifier = Modifier.padding(bottom = navInsets.calculateBottomPadding()),
            )
        }
    }
}

@Composable
private fun ProgressLine(loading: Boolean, progress: Int, hasUrl: Boolean) {
    val target = when {
        loading -> (progress / 100f).coerceIn(0.05f, 1f)
        hasUrl -> 1f
        else -> 0f
    }
    val width by animateFloatAsState(target, label = "progress")
    val color by animateColorAsState(
        if (loading) OriginColors.Lime else OriginColors.Line.copy(alpha = 0.5f),
        label = "progress-color",
    )
    Box(
        Modifier
            .fillMaxWidth()
            .height(3.dp)
            .clip(CircleShape)
            .background(OriginColors.SurfaceHigh),
    ) {
        Box(
            Modifier
                .fillMaxWidth(width)
                .height(3.dp)
                .clip(CircleShape)
                .background(color),
        )
    }
}

@Composable
private fun AddressPill(
    host: String,
    loading: Boolean,
    blocked: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PressableSurface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = OriginColors.Surface,
        border = BorderStroke(1.dp, OriginColors.Line),
        modifier = modifier.height(46.dp),
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(
                        if (blocked > 0) OriginColors.Lime.copy(alpha = 0.14f)
                        else OriginColors.Moss.copy(alpha = 0.14f),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                ShieldGlyph(
                    Modifier.size(13.dp),
                    tint = if (blocked > 0) OriginColors.Lime else OriginColors.Moss,
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = host.ifBlank { "Origin" },
                color = OriginColors.Ivory,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            if (blocked > 0 && !loading) {
                Spacer(Modifier.width(8.dp))
                Surface(shape = CircleShape, color = OriginColors.Lime.copy(alpha = 0.14f)) {
                    Text(
                        "$blocked",
                        color = OriginColors.Lime,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ChromeIcon(onClick: () -> Unit, label: String, content: @Composable () -> Unit) {
    PressableSurface(onClick = onClick, shape = CircleShape, color = Color.Transparent) {
        Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) { content() }
    }
}

@Composable
private fun BottomBar(
    engine: BrowserEngine,
    onHome: () -> Unit,
    onExtensions: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = OriginColors.Void,
        border = BorderStroke(1.dp, OriginColors.Line.copy(alpha = 0.5f)),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            BottomBarIcon(enabled = engine.canGoBack, onClick = { engine.goBack() }, label = "Back") {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, null, tint = it, modifier = Modifier.size(24.dp))
            }
            BottomBarIcon(enabled = engine.canGoForward, onClick = { engine.goForward() }, label = "Forward") {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = it, modifier = Modifier.size(24.dp))
            }
            PressableSurface(
                onClick = onHome,
                shape = RoundedCornerShape(16.dp),
                color = OriginColors.Lime,
            ) {
                Box(Modifier.size(width = 56.dp, height = 44.dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Home, "Home", tint = OriginColors.Deep, modifier = Modifier.size(22.dp))
                }
            }
            BottomBarIcon(enabled = true, onClick = onExtensions, label = "Extensions") {
                PuzzleGlyph(Modifier.size(20.dp), tint = it, accent = OriginColors.Lime.copy(alpha = 0.8f))
            }
            // balance slot: show blocked count as trust indicator
            Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                if (engine.pageBlocked > 0) {
                    Text(
                        formatCount(engine.pageBlocked),
                        color = OriginColors.Lime,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                } else {
                    Box(Modifier.size(5.dp).clip(CircleShape).background(OriginColors.Moss.copy(alpha = 0.5f)))
                }
            }
        }
    }
}

@Composable
private fun BottomBarIcon(
    enabled: Boolean,
    onClick: () -> Unit,
    label: String,
    icon: @Composable (Color) -> Unit,
) {
    val tint = if (enabled) OriginColors.Ivory else OriginColors.Muted.copy(alpha = 0.35f)
    PressableSurface(
        onClick = { if (enabled) onClick() },
        shape = CircleShape,
        color = Color.Transparent,
    ) {
        Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) { icon(tint) }
    }
}

@Composable
private fun EngineView(engine: BrowserEngine) {
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { context ->
            GeckoView(context).apply {
                setBackgroundColor(AndroidColor.parseColor("#0B120E"))
                setSession(engine.session)
            }
        },
        onRelease = { view -> view.releaseSession() },
    )
}

@Composable
private fun LoadError(engine: BrowserEngine, onHome: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(OriginColors.Deep, OriginColors.Void))
            ),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(28.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            Surface(
                shape = CircleShape,
                color = OriginColors.Copper.copy(alpha = 0.14f),
            ) {
                Box(Modifier.size(52.dp), contentAlignment = Alignment.Center) {
                    ShieldGlyph(Modifier.size(24.dp), tint = OriginColors.Copper)
                }
            }
            Spacer(Modifier.height(18.dp))
            SectionLabel("CONNECTION REFUSED")
            Spacer(Modifier.height(10.dp))
            Text(
                "This page cannot be\nloaded insecurely.",
                style = MaterialTheme.typography.headlineMedium,
                color = OriginColors.Ivory,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "Origin enforces HTTPS. Plain-text connections are blocked to protect you from interception and tampering.",
                color = OriginColors.Muted,
                fontSize = 13.sp,
                lineHeight = 20.sp,
            )
            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ActionPill("Retry", filled = true) { engine.reload() }
                ActionPill("Go home", filled = false, onClick = onHome)
            }
        }
    }
}

@Composable
private fun ActionPill(label: String, filled: Boolean, onClick: () -> Unit) {
    PressableSurface(
        onClick = onClick,
        shape = CircleShape,
        color = if (filled) OriginColors.Lime else Color.Transparent,
        border = if (filled) null else BorderStroke(1.dp, OriginColors.Line),
    ) {
        Text(
            label,
            color = if (filled) OriginColors.Deep else OriginColors.Ivory,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 11.dp),
        )
    }
}
