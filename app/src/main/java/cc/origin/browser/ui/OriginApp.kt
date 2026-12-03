package cc.origin.browser.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import cc.origin.browser.AppModel
import cc.origin.browser.Sheet

@Composable
fun OriginApp(model: AppModel) {
    OriginTheme {
        Box(
            Modifier
                .fillMaxSize()
                .background(OriginColors.Void),
        ) {
            if (model.homeVisible || model.engine == null) {
                LedgerHome(
                    weekTotal = model.ledger.weekTotal,
                    sessionBlocked = model.engine?.blockedSession ?: 0,
                    onOpen = model::open,
                    onLedger = { model.sheet = Sheet.Ledger },
                    onExtensions = model::openExtensions,
                )
            } else {
                BrowserScreen(model)
            }

            AnimatedVisibility(
                visible = model.showExtensions && model.sheet == null,
                enter = fadeIn() + slideInVertically { it / 6 },
                exit = fadeOut() + slideOutVertically { it / 6 },
            ) {
                ExtensionsHub(onClose = model::goBackFromOverlay)
            }

            OriginSheet(model)
        }

        BackHandler { model.handleBack() }
    }
}
