package com.coffemod.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/** Пудровый оттенок для внутренней окантовки стекла. */
private val Powder = Color(0xFFEAD7C4)

/** Фон приложения: глубокий шоколад без оранжевого оттенка. */
@Composable
fun GlassBackground(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF2A1A12), Color(0xFF1F130D), Color(0xFF170D08)),
                ),
            ),
    ) {
        content()
    }
}

/**
 * «Стеклянная» карточка в кофейной палитре:
 * полупрозрачная заливка, оранжевая грань и пудровая внутренняя окантовка.
 * Без тени и ripple — они давали видимый прямоугольник.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    tint: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }

    var base = modifier
        .clip(shape)
        .background(
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.11f),
                    Color.White.copy(alpha = 0.04f),
                ),
            ),
        )
        .border(
            BorderStroke(
                1.6.dp,
                Brush.linearGradient(
                    listOf(
                        CoffeeColors.Accent.copy(alpha = 0.90f),
                        CoffeeColors.Accent.copy(alpha = 0.50f),
                    ),
                ),
            ),
            shape,
        )

    if (onClick != null) {
        base = base.clickable(
            interactionSource = interaction,
            indication = null,
            onClick = onClick,
        )
    }

    Box(modifier = base) {
        // Пудровая внутренняя окантовка.
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(1.dp)
                .border(
                    BorderStroke(0.5.dp, Powder.copy(alpha = 0.40f)),
                    shape,
                ),
        )
        if (tint != null) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(tint.copy(alpha = 0.16f)),
            )
        }
        content()
    }
}

/** Стеклянная строка списка — чуть плотнее карточек. */
@Composable
fun GlassRow(
    modifier: Modifier = Modifier,
    tint: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        tint = tint,
        onClick = onClick,
        content = content,
    )
}
