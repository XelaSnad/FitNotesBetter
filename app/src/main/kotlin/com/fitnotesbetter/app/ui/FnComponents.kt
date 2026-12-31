package com.fitnotesbetter.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Shared building blocks that give every screen the FitNotes look: a solid blue action bar,
 * flat white list rows separated by hairlines, small upper-case section headers, coloured category dots.
 */

/** True when the active colour scheme is the dark one. */
@Composable
fun isDarkScheme(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

/** Action bar colour: blue in the light theme, near-black grey in the dark theme (as in FitNotes). */
@Composable
fun barColor(): Color = if (isDarkScheme()) Color(0xFF2B2B2B) else FnColors.Blue

/** Solid blue action bar. [navigation] is usually a menu or back button, [actions] sit at the end. */
@Composable
fun FnTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    navigation: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier.fillMaxWidth().background(barColor()).height(56.dp).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when {
            navigation != null -> navigation()
            onBack != null -> IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            else -> Box(Modifier.size(12.dp))
        }
        Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
            Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (subtitle != null) Text(subtitle, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, maxLines = 1)
        }
        actions()
    }
}

/** Small upper-case blue header that splits a list into sections. */
@Composable
fun FnSectionHeader(text: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        Text(
            text.uppercase(),
            color = FnColors.Blue, fontSize = 12.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 6.dp),
        )
        HorizontalDivider(color = FnColors.Blue, thickness = 1.dp)
    }
}

/** Flat list row: optional coloured dot, one or two lines of text, optional trailing content. */
@Composable
fun FnListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    dotColor: Color? = null,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Column(modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
        Row(
            Modifier.fillMaxWidth()
                .let { if (onClick != null) it.clickable(onClick = onClick) else it }
                .height(if (subtitle == null) 48.dp else 64.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (dotColor != null) CategoryDot(dotColor)
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurface)
                if (subtitle != null) {
                    Text(subtitle, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            trailing?.invoke()
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 0.5.dp)
    }
}

@Composable
fun CategoryDot(color: Color, size: androidx.compose.ui.unit.Dp = 14.dp) {
    Box(Modifier.size(size).clip(CircleShape).background(color))
}

/** Colour for a category by position, stable across screens. */
fun categoryColor(index: Int): Color = FnColors.Category[index.mod(FnColors.Category.size)]

/** Solid pill button in the accent colour, used for the main action on a screen. */
@Composable
fun FnButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, color: Color = FnColors.Blue) {
    Box(
        modifier.clip(androidx.compose.foundation.shape.RoundedCornerShape(3.dp)).background(color).clickable(onClick = onClick)
            .height(44.dp).padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text.uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp) }
}
