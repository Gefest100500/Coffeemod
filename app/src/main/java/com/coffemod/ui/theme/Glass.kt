package com.coffemod.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.coffemod.R

/** Фон: тёплый персиково-бежевый градиент. */
@Composable
fun GlassBackground(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFFDF3E8), Color(0xFFF6E5D3), Color(0xFFEFDCC7)),
                ),
            ),
    ) {
        Image(
            painter = painterResource(R.drawable.sakura_branch),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 48.dp, y = (-36).dp)
                .size(width = 300.dp, height = 400.dp)
                .alpha(0.22f),
        )
        content()
    }
}

/**
 * «Стеклянная» карточка на светлом фоне: плотное тёплое стекло,
 * медная грань и тонкая пудровая окантовка.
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
                    Color.White.copy(alpha = 0.75f),
                    Color.White.copy(alpha = 0.42f),
                ),
            ),
        )
        .border(
            BorderStroke(
                1.4.dp,
                Brush.linearGradient(
                    listOf(
                        CoffeeColors.Accent.copy(alpha = 0.60f),
                        CoffeeColors.Accent.copy(alpha = 0.35f),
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
        // Пудровая внутренняя окантовка — тонкая, сразу за медной.
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(1.dp)
                .border(
                    BorderStroke(0.5.dp, CoffeeColors.Border.copy(alpha = 0.80f)),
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
