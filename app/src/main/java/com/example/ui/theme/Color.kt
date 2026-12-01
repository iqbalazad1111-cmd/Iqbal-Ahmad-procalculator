package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Core Brand & Accent Colors (Swiss/Braun Tactile Studio Aesthetic)
val StudioAmber = Color(0xFFFF7A1A)
val StudioAmberLight = Color(0xFFFF9843)
val StudioAmberDeep = Color(0xFFE05E00)
val StudioTeal = Color(0xFF2DD4BF)
val StudioTealDark = Color(0xFF0D9488)
val StudioCoral = Color(0xFFFF5C5C)
val StudioCoralDark = Color(0xFFDC2626)

// Dark Mode Surfaces
val ObsidianBg = Color(0xFF0C0F14)
val ObsidianSurface = Color(0xFF141922)
val ObsidianSurfaceHigh = Color(0xFF1C2330)
val ObsidianKeyNum = Color(0xFF1B212C)
val ObsidianKeyFunc = Color(0xFF262F3E)
val ObsidianKeySci = Color(0xFF151C26)
val ObsidianBorder = Color(0xFF2A3444)
val ObsidianTextPrimary = Color(0xFFF3F6FA)
val ObsidianTextSecondary = Color(0xFF94A3B8)

// Light Mode Surfaces
val CeramicBg = Color(0xFFF2F4F8)
val CeramicSurface = Color(0xFFFFFFFF)
val CeramicSurfaceHigh = Color(0xFFE8ECF2)
val CeramicKeyNum = Color(0xFFFFFFFF)
val CeramicKeyFunc = Color(0xFFE1E7F0)
val CeramicKeySci = Color(0xFFEDF1F7)
val CeramicBorder = Color(0xFFD4DCE8)
val CeramicTextPrimary = Color(0xFF0F172A)
val CeramicTextSecondary = Color(0xFF475569)

@Immutable
data class CalcPalette(
    val displayBackground: Color,
    val displayBorder: Color,
    val numberKey: Color,
    val numberKeyContent: Color,
    val functionKey: Color,
    val functionKeyContent: Color,
    val operatorKey: Color,
    val operatorKeyContent: Color,
    val equalsKey: Color,
    val equalsKeyContent: Color,
    val scientificKey: Color,
    val scientificKeyContent: Color,
    val clearKey: Color,
    val clearKeyContent: Color,
    val keyBorder: Color,
    val livePreviewAccent: Color,
    val subtleLabel: Color
)

val DarkCalcPalette = CalcPalette(
    displayBackground = ObsidianSurface,
    displayBorder = ObsidianBorder,
    numberKey = ObsidianKeyNum,
    numberKeyContent = ObsidianTextPrimary,
    functionKey = ObsidianKeyFunc,
    functionKeyContent = ObsidianTextPrimary,
    operatorKey = Color(0xFF2D2118),
    operatorKeyContent = StudioAmberLight,
    equalsKey = StudioAmber,
    equalsKeyContent = Color(0xFF0C0F14),
    scientificKey = ObsidianKeySci,
    scientificKeyContent = StudioTeal,
    clearKey = Color(0xFF2C191D),
    clearKeyContent = StudioCoral,
    keyBorder = Color(0xFF283140),
    livePreviewAccent = StudioTeal,
    subtleLabel = ObsidianTextSecondary
)

val LightCalcPalette = CalcPalette(
    displayBackground = CeramicSurface,
    displayBorder = CeramicBorder,
    numberKey = CeramicKeyNum,
    numberKeyContent = CeramicTextPrimary,
    functionKey = CeramicKeyFunc,
    functionKeyContent = CeramicTextPrimary,
    operatorKey = Color(0xFFFFEDE0),
    operatorKeyContent = StudioAmberDeep,
    equalsKey = StudioAmberDeep,
    equalsKeyContent = Color.White,
    scientificKey = CeramicKeySci,
    scientificKeyContent = StudioTealDark,
    clearKey = Color(0xFFFEE2E2),
    clearKeyContent = StudioCoralDark,
    keyBorder = CeramicBorder,
    livePreviewAccent = StudioTealDark,
    subtleLabel = CeramicTextSecondary
)
