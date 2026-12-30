package com.enjoys.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp

val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = emptyList()
)

val nunitoFamily = FontFamily(
    Font(googleFont = GoogleFont("Nunito"), fontProvider = provider, weight = FontWeight.SemiBold),
    Font(googleFont = GoogleFont("Nunito"), fontProvider = provider, weight = FontWeight.Bold),
    Font(googleFont = GoogleFont("Nunito"), fontProvider = provider, weight = FontWeight.ExtraBold),
    Font(googleFont = GoogleFont("Nunito"), fontProvider = provider, weight = FontWeight.Black),
)

val EnjoysTypography = Typography(
    headlineLarge = TextStyle(fontFamily = nunitoFamily, fontWeight = FontWeight.Black, fontSize = 30.sp, letterSpacing = (-0.8).sp),
    headlineMedium = TextStyle(fontFamily = nunitoFamily, fontWeight = FontWeight.Black, fontSize = 22.sp, letterSpacing = (-0.5).sp),
    titleLarge = TextStyle(fontFamily = nunitoFamily, fontWeight = FontWeight.Black, fontSize = 18.sp),
    titleMedium = TextStyle(fontFamily = nunitoFamily, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp),
    bodyLarge = TextStyle(fontFamily = nunitoFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp),
    bodyMedium = TextStyle(fontFamily = nunitoFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp),
    bodySmall = TextStyle(fontFamily = nunitoFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextSecondary),
    labelLarge = TextStyle(fontFamily = nunitoFamily, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp),
    labelMedium = TextStyle(fontFamily = nunitoFamily, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, letterSpacing = 0.4.sp),
    labelSmall = TextStyle(fontFamily = nunitoFamily, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp),
)
