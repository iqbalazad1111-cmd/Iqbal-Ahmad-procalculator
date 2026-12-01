package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ApexTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily

enum class KeyVariant {
    NUMBER,
    FUNCTION,
    OPERATOR,
    EQUALS,
    SCIENTIFIC,
    CLEAR
}

@Composable
fun TactileKey(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: KeyVariant = KeyVariant.NUMBER,
    hapticsEnabled: Boolean = true,
    isActive: Boolean = false,
    fontSize: TextUnit = 22.sp,
    fontFamily: FontFamily = JetBrainsMonoFontFamily,
    shape: Shape = RoundedCornerShape(18.dp),
    contentDescription: String? = null,
    testTag: String = "key_$label",
    customContent: (@Composable () -> Unit)? = null
) {
    val palette = ApexTheme.calcPalette
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "key_scale"
    )

    val containerColor = when {
        isActive -> MaterialTheme.colorScheme.secondaryContainer
        variant == KeyVariant.NUMBER -> palette.numberKey
        variant == KeyVariant.FUNCTION -> palette.functionKey
        variant == KeyVariant.OPERATOR -> palette.operatorKey
        variant == KeyVariant.EQUALS -> palette.equalsKey
        variant == KeyVariant.SCIENTIFIC -> palette.scientificKey
        variant == KeyVariant.CLEAR -> palette.clearKey
        else -> palette.numberKey
    }

    val contentColor = when {
        isActive -> MaterialTheme.colorScheme.onSecondaryContainer
        variant == KeyVariant.NUMBER -> palette.numberKeyContent
        variant == KeyVariant.FUNCTION -> palette.functionKeyContent
        variant == KeyVariant.OPERATOR -> palette.operatorKeyContent
        variant == KeyVariant.EQUALS -> palette.equalsKeyContent
        variant == KeyVariant.SCIENTIFIC -> palette.scientificKeyContent
        variant == KeyVariant.CLEAR -> palette.clearKeyContent
        else -> palette.numberKeyContent
    }

    val borderColor: Color = when {
        isActive -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
        variant == KeyVariant.EQUALS -> Color.Transparent
        else -> palette.keyBorder
    }

    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .testTag(testTag),
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        border = if (borderColor != Color.Transparent) BorderStroke(1.dp, borderColor) else null,
        tonalElevation = if (variant == KeyVariant.EQUALS) 4.dp else 1.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = contentColor),
                    role = Role.Button,
                    onClickLabel = contentDescription ?: label,
                    onClick = {
                        if (hapticsEnabled) {
                            haptics.performHapticFeedback(
                                if (variant == KeyVariant.EQUALS) {
                                    HapticFeedbackType.LongPress
                                } else {
                                    HapticFeedbackType.TextHandleMove
                                }
                            )
                        }
                        onClick()
                    }
                )
                .padding(horizontal = 4.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                if (customContent != null) {
                    customContent()
                } else {
                    Text(
                        text = label,
                        fontFamily = if (variant == KeyVariant.SCIENTIFIC || variant == KeyVariant.CLEAR) {
                            SpaceGroteskFontFamily
                        } else {
                            fontFamily
                        },
                        fontWeight = when (variant) {
                            KeyVariant.EQUALS, KeyVariant.OPERATOR, KeyVariant.CLEAR -> FontWeight.Bold
                            KeyVariant.NUMBER -> FontWeight.Medium
                            else -> FontWeight.SemiBold
                        },
                        fontSize = fontSize,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
