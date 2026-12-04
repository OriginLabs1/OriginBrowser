package cc.origin.browser.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import cc.origin.browser.AppModel

@Composable
fun OriginApp(model: AppModel) {
    OriginTheme {
        Box(
            Modifier
                .fillMaxSize()
                .background(OriginColors.Void),
        ) {
            val showHome = model.homeVisible || model.engine == null
            AnimatedContent(
                targetState = showHome,
                transitionSpec = {
                    if (targetState) {
                        (fadeIn(tween(220)) + slideInHorizontally { -it / 12 }) togetherWith
                            (fadeOut(tween(180)) + slideOutHorizontally { it / 12 })
                    } else {
                        (fadeIn(tween(220)) + slideInHorizontally { it / 12 }) togetherWith
                            (fadeOut(tween(180)) + slideOutHorizontally { -it / 12 })
                    }
                },
                label = "root-nav",
            ) { isHome ->
                if (isHome) {
                    LedgerHome(
                        weekTotal = model.ledger.weekTotal,
                        sessionBlocked = model.engine?.blockedSession ?: 0,
                        onOpen = model::open,
                        onLedger = { model.sheet = cc.origin.browser.Sheet.Ledger },
                        onExtensions = model::openExtensions,
                    )
                } else {
                    BrowserScreen(model)
                }
            }

            AnimatedVisibility(
                visible = model.showExtensions && model.sheet == null,
                enter = fadeIn(tween(180)) + slideInVertically { it / 8 },
                exit = fadeOut(tween(160)) + slideOutVertically { it / 8 },
            ) {
                ExtensionsHub(onClose = model::goBackFromOverlay)
            }

            OriginSheet(model)
        }

        BackHandler { model.handleBack() }
    }
}
