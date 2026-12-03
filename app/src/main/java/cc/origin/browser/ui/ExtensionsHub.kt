package cc.origin.browser.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The Extensions Hub: where open extension support is explained, not hidden behind a
 * settings maze. v0.1 wires these cards to the GeckoView WebExtension bridge.
 */
@Composable
fun ExtensionsHub(onClose: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(OriginColors.Void)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp),
    ) {
        Spacer(Modifier.height(14.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "EXTENSIONS",
                color = OriginColors.Moss,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.2.sp,
            )
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(OriginColors.Surface)
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = "Close",
                    tint = OriginColors.Ivory,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = "Open by design.\nGuarded by policy.",
            style = androidx.compose.material3.MaterialTheme.typography.headlineLarge,
            color = OriginColors.Ivory,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Origin will run real WebExtensions — no walled garden, no store " +
                "gatekeeper. Every extension request still passes a single policy " +
                "chokepoint before it leaves the browser.",
            color = OriginColors.Muted,
            fontSize = 12.5.sp,
            lineHeight = 20.sp,
        )

        Spacer(Modifier.height(20.dp))

        SourceCard(
            kicker = "SOURCE 01",
            title = "Mozilla Add-ons",
            body = "Browse and install from AMO, the public extension catalogue.",
            status = "v0.1",
            accent = OriginColors.Lime,
        )
        Spacer(Modifier.height(10.dp))
        SourceCard(
            kicker = "SOURCE 02",
            title = "Origin Collection",
            body = "A small curated set, reviewed for permission honesty and upkeep.",
            status = "v0.1",
            accent = OriginColors.Copper,
        )
        Spacer(Modifier.height(10.dp))
        SourceCard(
            kicker = "SOURCE 03",
            title = "Sideload a signed .xpi",
            body = "Developers and power users can install builds they trust directly.",
            status = "v0.2",
            accent = OriginColors.Moss,
        )

        Spacer(Modifier.height(22.dp))
        SectionLabel("THE TRUST PIPELINE")
        Spacer(Modifier.height(10.dp))

        StepRow("01", "Signature", "The add-on's signature is verified before anything is parsed.")
        StepRow("02", "Permissions", "Requested capabilities are shown in plain language, not manifest jargon.")
        StepRow("03", "Policy review", "Host grants are explicit. Wildcards are a deliberate choice, never a default.")
        StepRow("04", "Runtime chokepoint", "Each network request is evaluated and written to a local audit log.")

        Spacer(Modifier.height(18.dp))

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = OriginColors.Surface,
            border = BorderStroke(1.dp, OriginColors.Line),
        ) {
            Column(Modifier.padding(16.dp)) {
                Tag("HONEST STATUS", OriginColors.Copper)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "v0.0.1 alpha ships the policy engine, its tests, and this Hub. " +
                        "The GeckoView WebExtension bridge lands in v0.1 — the contract " +
                        "is fixed before the plumbing is connected.",
                    color = OriginColors.Ivory,
                    fontSize = 11.5.sp,
                    lineHeight = 18.sp,
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        Text(
            text = "Nothing installed here can read another extension's data, and no " +
                "extension can phone home outside its granted hosts.",
            color = OriginColors.Moss,
            fontSize = 10.sp,
            lineHeight = 16.sp,
        )
        Spacer(Modifier.height(26.dp))
    }
}

@Composable
private fun SourceCard(
    kicker: String,
    title: String,
    body: String,
    status: String,
    accent: androidx.compose.ui.graphics.Color,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = OriginColors.Surface,
        border = BorderStroke(1.dp, OriginColors.Line),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionLabel(kicker)
                Spacer(Modifier.weight(1f))
                Tag(status, accent)
            }
            Spacer(Modifier.height(8.dp))
            Text(title, color = OriginColors.Ivory, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(3.dp))
            Text(body, color = OriginColors.Muted, fontSize = 11.sp, lineHeight = 17.sp)
        }
    }
}

@Composable
private fun StepRow(number: String, title: String, body: String) {
    Row(Modifier.padding(vertical = 6.dp)) {
        Text(
            text = number,
            color = OriginColors.Lime,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(26.dp).padding(top = 2.dp),
        )
        Column(Modifier.weight(1f)) {
            Text(title, color = OriginColors.Ivory, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
            Text(body, color = OriginColors.Muted, fontSize = 10.5.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun Tag(text: String, accent: androidx.compose.ui.graphics.Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(accent.copy(alpha = 0.1f))
            .padding(horizontal = 9.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            color = accent,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.1.sp,
        )
    }
}
