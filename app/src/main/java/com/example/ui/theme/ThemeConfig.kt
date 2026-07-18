package com.example.ui.theme

import androidx.compose.ui.graphics.Color

data class EMDRThemeStyle(
    val name: String,
    val background: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val primary: Color,
    val secondary: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val border: Color,
    val accent: Color,
    val isDark: Boolean
)

val EMDRStylesList = listOf(
    // 1. Natural Tones (Our classic warm, organic sand & moss theme)
    EMDRThemeStyle(
        name = "Natural Tones",
        background = Color(0xFFFDF8F3),
        textPrimary = Color(0xFF1A1C18),
        textSecondary = Color(0xFF5D6057),
        primary = Color(0xFF2D4F4F),
        secondary = Color(0xFFD1E6D3),
        surface = Color(0xFFF5EFE7),
        surfaceVariant = Color(0xFFEAE1D8),
        border = Color(0xFFE6DCCF),
        accent = Color(0xFFE9D5CA),
        isDark = false
    ),
    // 2. Cosmic Slate (Deep starry space feeling)
    EMDRThemeStyle(
        name = "Cosmic Slate",
        background = Color(0xFF0F0F13),
        textPrimary = Color(0xFFEEEEEE),
        textSecondary = Color(0xFFAAAAAA),
        primary = Color(0xFF00E5FF),
        secondary = Color(0xFF7C4DFF),
        surface = Color(0xFF1E1E2A),
        surfaceVariant = Color(0xFF2D2D3F),
        border = Color(0xFF3C3C54),
        accent = Color(0xFFFF4081),
        isDark = true
    ),
    // 3. Forest Zen (Lush organic greens)
    EMDRThemeStyle(
        name = "Forest Zen",
        background = Color(0xFF152219),
        textPrimary = Color(0xFFE2F0D9),
        textSecondary = Color(0xFF9EBA90),
        primary = Color(0xFF69F0AE),
        secondary = Color(0xFF2E7D32),
        surface = Color(0xFF1E3524),
        surfaceVariant = Color(0xFF26462E),
        border = Color(0xFF335C3E),
        accent = Color(0xFFA5D6A7),
        isDark = true
    ),
    // 4. Ocean Depths (Submarine glow)
    EMDRThemeStyle(
        name = "Ocean Depths",
        background = Color(0xFF0A192F),
        textPrimary = Color(0xFFE6F1FF),
        textSecondary = Color(0xFF8892B0),
        primary = Color(0xFF64FFDA),
        secondary = Color(0xFF172A45),
        surface = Color(0xFF112240),
        surfaceVariant = Color(0xFF1D3557),
        border = Color(0xFF233554),
        accent = Color(0xFF48CAE4),
        isDark = true
    ),
    // 5. Solar Sunset (Warm dusky heat)
    EMDRThemeStyle(
        name = "Solar Sunset",
        background = Color(0xFF1F1315),
        textPrimary = Color(0xFFFFEBEE),
        textSecondary = Color(0xFFEF9A9A),
        primary = Color(0xFFFF5252),
        secondary = Color(0xFF7B1FA2),
        surface = Color(0xFF311B1E),
        surfaceVariant = Color(0xFF4A141A),
        border = Color(0xFF6A1B29),
        accent = Color(0xFFFFB74D),
        isDark = true
    ),
    // 6. Mystic Lavender (Ethereal purple healing)
    EMDRThemeStyle(
        name = "Mystic Lavender",
        background = Color(0xFF13111C),
        textPrimary = Color(0xFFF1EDF7),
        textSecondary = Color(0xFFBCAAA4),
        primary = Color(0xFFD1C4E9),
        secondary = Color(0xFF5E35B1),
        surface = Color(0xFF211D32),
        surfaceVariant = Color(0xFF312C46),
        border = Color(0xFF453E60),
        accent = Color(0xFFE040FB),
        isDark = true
    ),
    // 7. Midnight ASMR (Ultra black low contrast)
    EMDRThemeStyle(
        name = "Midnight ASMR",
        background = Color(0xFF000000),
        textPrimary = Color(0xFFD6D6D6),
        textSecondary = Color(0xFF707070),
        primary = Color(0xFFFFFFFF),
        secondary = Color(0xFF1A1A1A),
        surface = Color(0xFF0D0D0D),
        surfaceVariant = Color(0xFF181818),
        border = Color(0xFF262626),
        accent = Color(0xFF8E8E8E),
        isDark = true
    ),
    // 8. Desert Warmth (Terracotta, sand and rich mud)
    EMDRThemeStyle(
        name = "Desert Warmth",
        background = Color(0xFFFAF2EC),
        textPrimary = Color(0xFF4A3E3D),
        textSecondary = Color(0xFF8B7775),
        primary = Color(0xFFD46A6A),
        secondary = Color(0xFFEAE1D8),
        surface = Color(0xFFF3E7DC),
        surfaceVariant = Color(0xFFE8D5C4),
        border = Color(0xFFD6C0AF),
        accent = Color(0xFFE2B4BD),
        isDark = false
    ),
    // 9. Northern Lights (Shifting solar winds)
    EMDRThemeStyle(
        name = "Northern Lights",
        background = Color(0xFF031417),
        textPrimary = Color(0xFFE0F2F1),
        textSecondary = Color(0xFF80CBC4),
        primary = Color(0xFF26A69A),
        secondary = Color(0xFF004D40),
        surface = Color(0xFF05242A),
        surfaceVariant = Color(0xFF00695C),
        border = Color(0xFF00897B),
        accent = Color(0xFFE040FB),
        isDark = true
    ),
    // 10. Sakura Breeze (Gentle romantic petals)
    EMDRThemeStyle(
        name = "Sakura Breeze",
        background = Color(0xFFFFF5F5),
        textPrimary = Color(0xFF4A2B2D),
        textSecondary = Color(0xFF9E777A),
        primary = Color(0xFFFF8A9A),
        secondary = Color(0xFFFFD1D6),
        surface = Color(0xFFFFE3E7),
        surfaceVariant = Color(0xFFFFCCD2),
        border = Color(0xFFFFA3B1),
        accent = Color(0xFFFF4081),
        isDark = false
    ),
    // 11. Ember Glow (Fireside calm)
    EMDRThemeStyle(
        name = "Ember Glow",
        background = Color(0xFF180E09),
        textPrimary = Color(0xFFFFF3E0),
        textSecondary = Color(0xFFFFB74D),
        primary = Color(0xFFFF9100),
        secondary = Color(0xFF4E1D0C),
        surface = Color(0xFF2B160E),
        surfaceVariant = Color(0xFF3F1F13),
        border = Color(0xFF5D2E1C),
        accent = Color(0xFFFF6D00),
        isDark = true
    ),
    // 12. Golden Hour (Beautiful sunny warmth)
    EMDRThemeStyle(
        name = "Golden Hour",
        background = Color(0xFFFFFDF5),
        textPrimary = Color(0xFF3E2723),
        textSecondary = Color(0xFF8D6E63),
        primary = Color(0xFFFFB300),
        secondary = Color(0xFFFFECB3),
        surface = Color(0xFFFFF8E1),
        surfaceVariant = Color(0xFFFFE082),
        border = Color(0xFFFFD54F),
        accent = Color(0xFFFF8F00),
        isDark = false
    ),
    // 13. Cloud Nine (Gentle therapeutic sky)
    EMDRThemeStyle(
        name = "Cloud Nine",
        background = Color(0xFFF1F6F9),
        textPrimary = Color(0xFF1F2833),
        textSecondary = Color(0xFF90A4AE),
        primary = Color(0xFF3498DB),
        secondary = Color(0xFFE1F5FE),
        surface = Color(0xFFE3F2FD),
        surfaceVariant = Color(0xFFBBDEFB),
        border = Color(0xFF90CAF9),
        accent = Color(0xFF0288D1),
        isDark = false
    ),
    // 14. Abyssal Void (Silent ultra deep blue)
    EMDRThemeStyle(
        name = "Abyssal Void",
        background = Color(0xFF030811),
        textPrimary = Color(0xFFB0C4DE),
        textSecondary = Color(0xFF5A6B7C),
        primary = Color(0xFF1E90FF),
        secondary = Color(0xFF0A1526),
        surface = Color(0xFF0D1B2E),
        surfaceVariant = Color(0xFF132A42),
        border = Color(0xFF1C3A5A),
        accent = Color(0xFF00BFFF),
        isDark = true
    ),
    // 15. Matcha Latte (Creamy mint tea)
    EMDRThemeStyle(
        name = "Matcha Latte",
        background = Color(0xFFF7F9F5),
        textPrimary = Color(0xFF2C3E25),
        textSecondary = Color(0xFF6B8E23),
        primary = Color(0xFF8FBC8F),
        secondary = Color(0xFFE8EFE5),
        surface = Color(0xFFECF3E9),
        surfaceVariant = Color(0xFFDFEAD9),
        border = Color(0xFFCDDEC2),
        accent = Color(0xFF9ACD32),
        isDark = false
    ),
    // 16. Tundra Frost (Glacier cool serenity)
    EMDRThemeStyle(
        name = "Tundra Frost",
        background = Color(0xFFF4F8FA),
        textPrimary = Color(0xFF2C3E50),
        textSecondary = Color(0xFF7F8C8D),
        primary = Color(0xFF95A5A6),
        secondary = Color(0xFFBDC3C7),
        surface = Color(0xFFECF0F1),
        surfaceVariant = Color(0xFFD2D7D9),
        border = Color(0xFFBDC3C7),
        accent = Color(0xFF2980B9),
        isDark = false
    ),
    // 17. Sage Whisper (Muted, highly peaceful sage)
    EMDRThemeStyle(
        name = "Sage Whisper",
        background = Color(0xFFE8EAE6),
        textPrimary = Color(0xFF2F3E34),
        textSecondary = Color(0xFF667B6B),
        primary = Color(0xFF829483),
        secondary = Color(0xFFC7CDC5),
        surface = Color(0xFFD7DDD5),
        surfaceVariant = Color(0xFFC7CFC5),
        border = Color(0xFFB5BEB2),
        accent = Color(0xFF556B2F),
        isDark = false
    ),
    // 18. Plum Sanctuary (Rich therapeutic plum)
    EMDRThemeStyle(
        name = "Plum Sanctuary",
        background = Color(0xFF1E101D),
        textPrimary = Color(0xFFF4E8F3),
        textSecondary = Color(0xFFC19EBF),
        primary = Color(0xFFEC407A),
        secondary = Color(0xFF4A154B),
        surface = Color(0xFF351C34),
        surfaceVariant = Color(0xFF462744),
        border = Color(0xFF5C335A),
        accent = Color(0xFFFF4081),
        isDark = true
    ),
    // 19. Autumn Woods (Golden sienna)
    EMDRThemeStyle(
        name = "Autumn Woods",
        background = Color(0xFF1E120A),
        textPrimary = Color(0xFFFAEDE3),
        textSecondary = Color(0xFFD4A373),
        primary = Color(0xFFE76F51),
        secondary = Color(0xFF3A2210),
        surface = Color(0xFF2E1B0D),
        surfaceVariant = Color(0xFF3E2512),
        border = Color(0xFF5C361A),
        accent = Color(0xFFF4A261),
        isDark = true
    ),
    // 20. Ethereal Void (Deep cosmic dust)
    EMDRThemeStyle(
        name = "Ethereal Void",
        background = Color(0xFF040209),
        textPrimary = Color(0xFFECE5F5),
        textSecondary = Color(0xFFAB94C8),
        primary = Color(0xFF8E24AA),
        secondary = Color(0xFF1D0E30),
        surface = Color(0xFF140B22),
        surfaceVariant = Color(0xFF201235),
        border = Color(0xFF311C51),
        accent = Color(0xFFD500F9),
        isDark = true
    )
)
