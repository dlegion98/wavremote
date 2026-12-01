package com.dayo.wavremote

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/*
 * Wide screens (an unfolded phone, a tablet, landscape on a big phone).
 * The layout is decided from the space the app actually has, not from the device model,
 * so it switches by itself when a folding phone is opened or closed.
 */

/** Windows at least this wide get the side rail and two-column layouts. */
val WIDE_BREAKPOINT: Dp = 600.dp

/** Most a single column of settings or text should stretch to. */
val READABLE_WIDTH: Dp = 640.dp

/** Most the two-column Overview and Devices layouts should stretch to. */
val WIDE_CONTENT_WIDTH: Dp = 1200.dp

/** True when the app window is wide enough for the two-column layout. */
val LocalWide = compositionLocalOf { false }

/** Measures the window and tells everything below whether it's wide. */
@Composable
fun AdaptiveRoot(content: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= WIDE_BREAKPOINT
        CompositionLocalProvider(LocalWide provides wide) { content() }
    }
}

/**
 * Centres [content] and stops it growing past [maxWidth]. On a narrow phone this changes nothing,
 * because the screen is already narrower than the limit.
 */
@Composable
fun CenteredColumn(maxWidth: Dp = READABLE_WIDTH, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Box(Modifier.widthIn(max = maxWidth).fillMaxSize()) { content() }
    }
}
