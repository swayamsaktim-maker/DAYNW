package com.swayam.jarvisassistant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.swayam.jarvisassistant.ui.theme.CardGlowBorder
import com.swayam.jarvisassistant.ui.theme.CyanNeon
import com.swayam.jarvisassistant.ui.theme.DarkNavyBorder
import com.swayam.jarvisassistant.ui.theme.DarkNavySurface

@Composable
fun JarvisCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    glowEffect: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val borderStroke = if (glowEffect) {
        BorderStroke(
            1.dp,
            Brush.horizontalGradient(
                colors = listOf(CyanNeon.copy(alpha = 0.6f), Color.Transparent, CyanNeon.copy(alpha = 0.3f))
            )
        )
    } else {
        BorderStroke(1.dp, DarkNavyBorder)
    }

    Surface(
        modifier = modifier
            .then(
                if (glowEffect) {
                    Modifier.shadow(8.dp, shape, ambientColor = CyanNeon, spotColor = CyanNeon)
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable { onClick() }
                } else {
                    Modifier
                }
            ),
        shape = shape,
        color = DarkNavySurface,
        border = borderStroke
    ) {
        Box(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}
