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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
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
        scrimColor = Color.Black.copy(alpha = 0.6f),
        dragHandle = null,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 22.dp, end = 22.dp, top = 20.dp, bottom = 26.dp),
        ) {
            Box(
                Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(width = 34.dp, height = 3.dp)
                    .clip(RoundedCornerShape(50))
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

    Text("MENU", color = OriginColors.Moss, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 2.sp)
    Spacer(Modifier.height(14.dp))

    MenuRow("Home", "Ledger and quick paths") { model.goHome() }
    MenuRow("Extensions Hub", "AMO, curated collection, sideload") { model.openExtensions() }
    MenuRow("Protections", "What is on, and what is refused") { model.sheet = Sheet.Protections }
    if (address.isNotBlank()) {
        MenuRow("Copy address", address) { model.copyAddress() }
        MenuRow("Share", "Send this page through another app") { model.shareAddress() }
    }
    MenuRow("Make Origin your browser", "System default-browser request") { model.requestDefaultBrowser() }
    MenuRow("About Origin", "Version, license, links") { model.sheet = Sheet.About }
}

@Composable
private fun MenuRow(title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = OriginColors.Ivory, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = OriginColors.Muted, fontSize = 10.5.sp, maxLines = 1)
        }
        Text("→", color = OriginColors.Moss, fontSize = 13.sp)
    }
}

@Composable
private fun LedgerSheet(model: AppModel) {
    val categories = model.ledger.categories().entries.sortedByDescending { it.value }
    val total = model.ledger.weekTotal
    val max = categories.maxOfOrNull { it.value }?.coerceAtLeast(1L) ?: 1L

    SectionLabel("PRIVACY LEDGER")
    Spacer(Modifier.height(8.dp))
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            text = formatCount(total),
            color = OriginColors.Ivory,
            fontFamily = Instrument,
            fontSize = 40.sp,
            lineHeight = 42.sp,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "trackers denied\nthis week",
            color = OriginColors.Muted,
            fontSize = 10.5.sp,
            lineHeight = 15.sp,
            modifier = Modifier.padding(bottom = 4.dp),
        )
    }
    Spacer(Modifier.height(4.dp))
    Text(
        text = "Stored only on this device. Cleared every Monday.",
        color = OriginColors.Moss,
        fontSize = 10.sp,
    )

    Spacer(Modifier.height(20.dp))

    if (categories.isEmpty()) {
        Text(
            text = "No trackers yet. Load a page and the ledger starts counting — " +
                "locally, with no server involved.",
            color = OriginColors.Muted,
            fontSize = 12.sp,
            lineHeight = 19.sp,
        )
    } else {
        categories.forEachIndexed { index, (label, value) ->
            val tint = when (index % 3) {
                0 -> OriginColors.Lime
                1 -> OriginColors.Copper
                else -> OriginColors.Moss
            }
            Column(Modifier.padding(vertical = 7.dp)) {
                Row {
                    Text(label, color = OriginColors.Ivory, fontSize = 11.5.sp, modifier = Modifier.weight(1f))
                    Text(formatCount(value), color = OriginColors.Muted, fontSize = 11.sp)
                }
                Spacer(Modifier.height(5.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(OriginColors.SurfaceHigh),
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(value.toFloat() / max.toFloat())
                            .height(4.dp)
                            .background(tint),
                    )
                }
            }
        }
    }

    Spacer(Modifier.height(20.dp))
    Text(
        text = "Origin never transmits ledger data. There is no analytics endpoint to " +
            "send it to.",
        color = OriginColors.Moss,
        fontSize = 9.5.sp,
        lineHeight = 15.sp,
    )
}

@Composable
private fun ProtectionsSheet() {
    SectionLabel("HARD DEFAULTS")
    Spacer(Modifier.height(8.dp))
    Text(
        "Protections that are not switches.",
        style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
        color = OriginColors.Ivory,
    )
    Spacer(Modifier.height(14.dp))

    listOf(
        "Strict ETP" to "Trackers, cryptominers, fingerprinters and social pixels denied by default.",
        "HTTPS only" to "Plain-text loads are refused, not silently upgraded.",
        "First-party cookie isolation" to "Every site gets its own jar. Cross-site cookies are blocked.",
        "Private mode = no cookies" to "Not 'cleared on exit'. Absent.",
        "Query stripping" to "Known tracking parameters are stripped from navigations.",
        "Encrypted DNS" to "DoH first, with a resolver we can name.",
        "No telemetry" to "No crash pings, no usage pings, no account. The app cannot phone home.",
        "Deny-by-default permissions" to "Camera, mic, location and notifications are asked for, never assumed.",
    ).forEach { (title, body) ->
        Row(Modifier.padding(vertical = 7.dp)) {
            Box(
                Modifier
                    .padding(top = 5.dp)
                    .size(5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(OriginColors.Lime),
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, color = OriginColors.Ivory, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                Text(body, color = OriginColors.Muted, fontSize = 10.5.sp, lineHeight = 16.sp)
            }
        }
    }

    Spacer(Modifier.height(8.dp))
    Text(
        "Per-site exceptions exist in v0.1 — visible, revocable, never silent.",
        color = OriginColors.Moss,
        fontSize = 9.5.sp,
    )
}

@Composable
private fun AboutSheet() {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        OrbitMark(Modifier.size(54.dp))
    }
    Spacer(Modifier.height(12.dp))
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text("Origin Browser", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium, color = OriginColors.Ivory)
    }
    Spacer(Modifier.height(4.dp))
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text(
            "v${BuildConfig.VERSION_NAME} · Gecko 161 · arm64",
            color = OriginColors.Muted,
            fontSize = 10.sp,
        )
    }
    Spacer(Modifier.height(18.dp))
    Text(
        text = "A browser that keeps its promises quietly. Built on GeckoView, licensed " +
            "MPL-2.0, distributed outside app stores with signed builds and " +
            "verifiable provenance.",
        color = OriginColors.Muted,
        fontSize = 11.5.sp,
        lineHeight = 18.sp,
    )
    Spacer(Modifier.height(14.dp))
    listOf(
        "Website" to "https://originbrowser.cculture.net",
        "Source" to "https://github.com/OriginLabs1/OriginBrowser",
        "License" to "MPL-2.0 · GeckoView © Mozilla",
    ).forEach { (label, value) ->
        Row(Modifier.padding(vertical = 5.dp)) {
            Text(label, color = OriginColors.Moss, fontSize = 9.5.sp, modifier = Modifier.width(64.dp).padding(top = 1.dp))
            Text(value, color = OriginColors.Ivory, fontSize = 10.5.sp)
        }
    }
    Spacer(Modifier.height(14.dp))
    Text(
        text = "Alpha software. Expect rough edges, not a polished daily driver — yet.",
        color = OriginColors.Copper,
        fontSize = 9.5.sp,
        lineHeight = 15.sp,
    )
}
