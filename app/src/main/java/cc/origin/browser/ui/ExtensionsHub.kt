package cc.origin.browser.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ExtensionsHub(onClose: () -> Unit) {
    val status = WindowInsets.statusBars.asPaddingValues()
    val nav = WindowInsets.navigationBars.asPaddingValues()

    Box(
        Modifier
            .fillMaxSize()
            .background(OriginColors.Void),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(OriginColors.Deep, OriginColors.Void, OriginColors.Void)
                    )
                ),
        )
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    top = status.calculateTopPadding() + 14.dp,
                    bottom = nav.calculateBottomPadding() + 28.dp,
                    start = 20.dp,
                    end = 20.dp,
                ),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Tag("EXTENSIONS HUB", color = OriginColors.Moss)
                Spacer(Modifier.weight(1f))
                PressableSurface(
                    onClick = onClose,
                    shape = CircleShape,
                    color = OriginColors.Surface,
                    border = BorderStroke(1.dp, OriginColors.Line),
                ) {
                    Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Close, "Close", tint = OriginColors.Ivory, modifier = Modifier.size(20.dp))
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = "Open extensions.\nStrict control.",
                style = MaterialTheme.typography.displayMedium,
                color = OriginColors.Ivory,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Origin is built to run real WebExtensions without a walled garden. Every extension request passes one local policy chokepoint before it leaves the browser.",
                color = OriginColors.Muted,
                fontSize = 13.sp,
                lineHeight = 20.sp,
            )

            Spacer(Modifier.height(24.dp))
            SectionHeader("INSTALL SOURCES")
            Spacer(Modifier.height(12.dp))

            SourceCard(
                kicker = "01",
                title = "Mozilla Add-ons",
                body = "Install from AMO with transparent permissions and origin grants.",
                status = "v0.1",
                accent = OriginColors.Lime,
            )
            Spacer(Modifier.height(10.dp))
            SourceCard(
                kicker = "02",
                title = "Origin Collection",
                body = "A curated set reviewed for permission honesty, upkeep, and trust.",
                status = "v0.1",
                accent = OriginColors.Copper,
            )
            Spacer(Modifier.height(10.dp))
            SourceCard(
                kicker = "03",
                title = "Sideload signed .xpi",
                body = "Power users and developers can install builds they explicitly trust.",
                status = "v0.2",
                accent = OriginColors.Moss,
            )

            Spacer(Modifier.height(24.dp))
            SectionHeader("TRUST PIPELINE")
            Spacer(Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = OriginColors.Surface.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, OriginColors.Line),
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    StepRow("1", "Signature verified", "The add-on package is checked before it is parsed.")
                    StepRow("2", "Permissions explained", "Capabilities are shown in plain language.")
                    StepRow("3", "Explicit host grants", "Wildcards are never a silent default.")
                    StepRow("4", "Runtime chokepoint", "Every request is evaluated and logged locally.")
                }
            }

            Spacer(Modifier.height(18.dp))
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = OriginColors.Lime.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, OriginColors.Lime.copy(alpha = 0.18f)),
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text("Current status", color = OriginColors.Lime, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "v0.0.1 ships the policy engine, tests, and this hub. The GeckoView WebExtension bridge lands in v0.1 — the contract is fixed before plumbing is connected.",
                        color = OriginColors.Ivory,
                        fontSize = 12.sp,
                        lineHeight = 19.sp,
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Text(
                "No extension can phone home outside its granted hosts. No telemetry leaves this device.",
                color = OriginColors.Moss,
                fontSize = 11.sp,
                lineHeight = 17.sp,
            )
        }
    }
}

@Composable
private fun SourceCard(
    kicker: String,
    title: String,
    body: String,
    status: String,
    accent: Color,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = OriginColors.Surface.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, OriginColors.Line),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Box(
                Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(kicker, color = accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(title, color = OriginColors.Ivory, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Tag(status, color = accent)
                }
                Spacer(Modifier.height(4.dp))
                Text(body, color = OriginColors.Muted, fontSize = 11.sp, lineHeight = 17.sp)
            }
        }
    }
}

@Composable
private fun StepRow(number: String, title: String, body: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(OriginColors.SurfaceHigh),
            contentAlignment = Alignment.Center,
        ) {
            Text(number, color = OriginColors.Lime, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = OriginColors.Ivory, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(body, color = OriginColors.Muted, fontSize = 11.sp, lineHeight = 16.sp)
        }
    }
}
