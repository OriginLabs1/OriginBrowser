package cc.origin.browser.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cc.origin.browser.AppModel
import cc.origin.browser.BuildConfig
import cc.origin.browser.Sheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OriginSheet(model: AppModel) {
    val sheet = model.sheet ?: return
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = { model.sheet = null },
        sheetState = state,
        containerColor = OriginColors.Deep,
        contentColor = OriginColors.Ivory,
        scrimColor = Color.Black.copy(alpha = 0.65f),
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 28.dp),
        ) {
            Box(
                Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(OriginColors.Line),
            )
            Spacer(Modifier.height(20.dp))

            when (sheet) {
                Sheet.Menu -> MenuSheet(model)
                Sheet.Ledger -> LedgerSheet(model)
                Sheet.Protections -> ProtectionsSheet()
                Sheet.About -> AboutSheet()
            }
        }
    }
}

@Composable
private fun MenuSheet(model: AppModel) {
    val address = model.engine?.url.orEmpty()
    SheetHeader("Menu", "Where you want to go next")

    MenuRow("Home", "Return to your private start screen") { model.goHome() }
    MenuRow("Extensions", "AMO, curated collection, sideload") { model.openExtensions() }
    MenuRow("Protections", "What Origin blocks by default") { model.sheet = Sheet.Protections }
    if (address.isNotBlank()) {
        MenuRow("Copy address", address, singleLine = true) { model.copyAddress() }
        MenuRow("Share page", "Send this page to another app") { model.shareAddress() }
    }
    MenuRow("Set as default browser", "Open system default-browser settings") { model.requestDefaultBrowser() }
    MenuRow("About Origin", "Version, license, and project links") { model.sheet = Sheet.About }
}

@Composable
private fun MenuRow(title: String, subtitle: String, singleLine: Boolean = false, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = OriginColors.Surface.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, OriginColors.Line.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    ) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, color = OriginColors.Ivory, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(2.dp))
                Text(
                    subtitle,
                    color = OriginColors.Muted,
                    fontSize = 11.sp,
                    maxLines = if (singleLine) 1 else 2,
                )
            }
            Text("›", color = OriginColors.Moss, fontSize = 20.sp)
        }
    }
}

@Composable
private fun LedgerSheet(model: AppModel) {
    val categories = model.ledger.categories().entries.sortedByDescending { it.value }
    val total = model.ledger.weekTotal
    val max = categories.maxOfOrNull { it.value }?.coerceAtLeast(1L) ?: 1L

    SheetHeader("Privacy Ledger", "Stored only on this device. Resets weekly.")

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = OriginColors.Surface,
        border = BorderStroke(1.dp, OriginColors.Line),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(formatCount(total), color = OriginColors.Lime, fontFamily = GoogleSans, fontSize = 44.sp, lineHeight = 44.sp)
                Text("trackers denied this week", color = OriginColors.Muted, fontSize = 12.sp)
            }
            Box(
                Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(OriginColors.Lime.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                ShieldGlyph(Modifier.size(24.dp), tint = OriginColors.Lime)
            }
        }
    }

    Spacer(Modifier.height(18.dp))

    if (categories.isEmpty()) {
        Text(
            "No trackers blocked yet. Browse a page and the ledger will fill in locally.",
            color = OriginColors.Muted,
            fontSize = 12.sp,
            lineHeight = 19.sp,
        )
    } else {
        SectionHeader("BY CATEGORY")
        Spacer(Modifier.height(10.dp))
        categories.forEachIndexed { index, (label, value) ->
            val tint = when (index % 3) {
                0 -> OriginColors.Lime
                1 -> OriginColors.Copper
                else -> OriginColors.Moss
            }
            Column(Modifier.padding(vertical = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(label, color = OriginColors.Ivory, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                    Text(formatCount(value), color = OriginColors.Muted, fontSize = 11.sp)
                }
                Spacer(Modifier.height(6.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(OriginColors.SurfaceHigh),
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth((value.toFloat() / max.toFloat()).coerceIn(0.02f, 1f))
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(tint),
                    )
                }
            }
        }
    }

    Spacer(Modifier.height(18.dp))
    InfoCallout("Origin never transmits ledger data. There is no analytics endpoint to send it to.")
}

@Composable
private fun ProtectionsSheet() {
    SheetHeader("Hard defaults", "Protections that are on — not toggles buried in settings.")

    val items = listOf(
        "Strict ETP" to "Trackers, cryptominers, fingerprinters and social pixels blocked by default.",
        "HTTPS only" to "Plain-text loads are refused, not silently upgraded.",
        "Cookie isolation" to "First-party isolation; private mode accepts no cookies.",
        "Query stripping" to "Known tracking parameters are removed from navigations.",
        "Encrypted DNS" to "DoH first, using a named resolver.",
        "No telemetry" to "No crash pings, usage pings, account, or remote config.",
        "Deny-by-default prompts" to "Camera, mic, location and notifications are never assumed.",
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEach { (title, body) ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = OriginColors.Surface.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, OriginColors.Line.copy(alpha = 0.7f)),
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                    Box(Modifier.padding(top = 6.dp).size(6.dp).clip(CircleShape).background(OriginColors.Lime))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(title, color = OriginColors.Ivory, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(2.dp))
                        Text(body, color = OriginColors.Muted, fontSize = 11.sp, lineHeight = 16.sp)
                    }
                }
            }
        }
    }

    Spacer(Modifier.height(14.dp))
    InfoCallout("Per-site exceptions are planned as visible, revocable controls — never silent defaults.")
}

@Composable
private fun AboutSheet() {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Box(
            Modifier.size(72.dp).clip(RoundedCornerShape(22.dp)).background(OriginColors.Surface),
            contentAlignment = Alignment.Center,
        ) {
            OrbitMark(Modifier.size(40.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text("Origin Browser", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium, color = OriginColors.Ivory)
        Spacer(Modifier.height(4.dp))
        Text("v${BuildConfig.VERSION_NAME} · Gecko 161 · arm64", color = OriginColors.Muted, fontSize = 11.sp)
    }

    Spacer(Modifier.height(20.dp))
    Text(
        "A browser that keeps its promises quietly. Built on GeckoView, licensed MPL-2.0, distributed with signed builds and verifiable provenance.",
        color = OriginColors.Muted,
        fontSize = 12.sp,
        lineHeight = 19.sp,
    )

    Spacer(Modifier.height(16.dp))
    val links = listOf(
        "Website" to "originbrowser.cculture.net",
        "Source" to "github.com/OriginLabs1/OriginBrowser",
        "License" to "MPL-2.0 · GeckoView © Mozilla",
    )
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = OriginColors.Surface.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, OriginColors.Line.copy(alpha = 0.7f)),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            links.forEach { (label, value) ->
                Row {
                    Text(label, color = OriginColors.Moss, fontSize = 10.sp, modifier = Modifier.width(64.dp))
                    Text(value, color = OriginColors.Ivory, fontSize = 11.sp)
                }
            }
        }
    }

    Spacer(Modifier.height(14.dp))
    InfoCallout("Alpha software. Expect rough edges — not a polished daily driver yet.", tint = OriginColors.Copper)
}

@Composable
private fun SheetHeader(title: String, subtitle: String) {
    Text(title, style = androidx.compose.material3.MaterialTheme.typography.headlineMedium, color = OriginColors.Ivory)
    Spacer(Modifier.height(4.dp))
    Text(subtitle, color = OriginColors.Muted, fontSize = 12.sp, lineHeight = 18.sp)
    Spacer(Modifier.height(18.dp))
}

@Composable
private fun InfoCallout(text: String, tint: Color = OriginColors.Moss) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = tint.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.16f)),
    ) {
        Text(
            text,
            color = OriginColors.Ivory.copy(alpha = 0.92f),
            fontSize = 11.sp,
            lineHeight = 17.sp,
            modifier = Modifier.padding(14.dp),
        )
    }
}
