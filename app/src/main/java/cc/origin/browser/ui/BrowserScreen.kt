package cc.origin.browser.ui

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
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

/**
 * The page view plus a deliberately thin chrome: one address pill, one row of controls.
 * The web content owns the screen; Origin does not decorate it.
 */
@Composable
fun BrowserScreen(model: AppModel) {
    val engine = model.engine ?: return
    val url = engine.url
    val host = UrlResolver.displayHost(url)

    Column(
        Modifier
            .fillMaxSize()
            .background(OriginColors.Void)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AddressPill(
                host = host,
                loading = engine.loading,
                blocked = engine.pageBlocked,
                onClick = { model.goHome() },
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(4.dp))
            IconButton(
                icon = if (engine.loading) Icons.Filled.Clear else Icons.Filled.Refresh,
                description = if (engine.loading) "Stop" else "Reload",
                onClick = { if (engine.loading) engine.stop() else engine.reload() },
            )
            IconButton(
                icon = Icons.Filled.MoreVert,
                description = "Menu",
                onClick = { model.sheet = Sheet.Menu },
            )
        }

        // Progress hairline. Two dp, no spinner, no layout shift.
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.5.dp)
                .background(OriginColors.Deep),
        ) {
            val fraction = if (engine.loading) engine.progress / 100f else if (url.isNotBlank()) 1f else 0f
            Box(
                Modifier
                    .fillMaxWidth(fraction.coerceIn(0f, 1f))
                    .height(1.5.dp)
                    .background(if (engine.loading) OriginColors.Lime else OriginColors.Line),
            )
        }

        Box(Modifier.weight(1f)) {
            EngineView(engine)

            if (engine.loadFailed) {
                LoadError(engine, onHome = model::goHome)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                icon = Icons.Filled.KeyboardArrowLeft,
                description = "Back",
                enabled = engine.canGoBack,
                onClick = { engine.goBack() },
            )
            IconButton(
                icon = Icons.Filled.KeyboardArrowRight,
                description = "Forward",
                enabled = engine.canGoForward,
                onClick = { engine.goForward() },
            )
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { model.goHome() }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OrbitMark(Modifier.size(15.dp))
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = "HOME",
                        color = OriginColors.Muted,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.4.sp,
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            IconButton(
                icon = null,
                description = "Extensions",
                onClick = model::openExtensions,
            ) {
                PuzzleGlyph(Modifier.size(20.dp), tint = OriginColors.Muted)
            }
        }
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
    Row(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(50))
            .background(OriginColors.Surface)
            .border(1.dp, OriginColors.Line, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ShieldGlyph(
            modifier = Modifier.size(15.dp),
            tint = if (blocked > 0) OriginColors.Lime else OriginColors.Moss,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = host,
            color = OriginColors.Ivory,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        if (blocked > 0 && !loading) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = "$blocked",
                color = OriginColors.Lime,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun IconButton(
    icon: ImageVector?,
    description: String,
    enabled: Boolean = true,
    onClick: () -> Unit,
    content: (@Composable () -> Unit)? = null,
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        val tint = if (enabled) OriginColors.Ivory else OriginColors.Line
        if (icon != null) {
            Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(20.dp))
        } else {
            content?.invoke()
        }
    }
}

/**
 * One GeckoView for one session. The view is remembered by Compose's view cache, so
 * configuration changes do not tear down the engine surface.
 */
@Composable
private fun EngineView(engine: BrowserEngine) {
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { context ->
            GeckoView(context).apply {
                setBackgroundColor(android.graphics.Color.parseColor("#070A08"))
                setSession(engine.session)
            }
        },
        // Leaving the browser for Ledger Home removes this view. Detach the session so
        // the same session can be attached again when the user opens another page;
        // GeckoSession supports only one view at a time.
        onRelease = { view -> view.releaseSession() },
    )
}

@Composable
private fun LoadError(engine: BrowserEngine, onHome: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OriginColors.Void)
            .padding(28.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        SectionLabel("CONNECTION REFUSED")
        Spacer(Modifier.height(10.dp))
        Text(
            text = "That page would not load\nover a trusted connection.",
            style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
            color = OriginColors.Ivory,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Origin only speaks HTTPS. If the site requires a plain-text " +
                "connection, it stays closed.",
            color = OriginColors.Muted,
            fontSize = 12.sp,
            lineHeight = 19.sp,
        )
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill("RELOAD", OriginColors.Lime) { engine.reload() }
            Pill("GO HOME", OriginColors.Muted, onClick = onHome)
        }
    }
}

@Composable
private fun Pill(label: String, tint: androidx.compose.ui.graphics.Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .border(1.dp, OriginColors.Line, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Text(label, color = tint, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp)
    }
}
