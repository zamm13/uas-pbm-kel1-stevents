package com.kelompok1.stevents.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.kelompok1.stevents.data.Kategori

@Composable
fun kategoriColor(kategori: Kategori): Color =
    kategoriColor(kategori, LocalSteventsDarkTheme.current)

fun kategoriColor(kategori: Kategori, isDark: Boolean): Color {
    return when (kategori) {
        Kategori.KULIAH -> if (isDark) KuliahDark else KuliahLight
        Kategori.UJIAN -> if (isDark) UjianDark else UjianLight
        Kategori.ACARA -> if (isDark) AcaraDark else AcaraLight
        Kategori.ORGANISASI -> if (isDark) OrganisasiDark else OrganisasiLight
    }
}

@Composable
fun kategoriBgColor(kategori: Kategori): Color {
    val isDark = LocalSteventsDarkTheme.current
    return when (kategori) {
        Kategori.KULIAH -> if (isDark) KuliahBgDark else KuliahBgLight
        Kategori.UJIAN -> if (isDark) UjianBgDark else UjianBgLight
        Kategori.ACARA -> if (isDark) AcaraBgDark else AcaraBgLight
        Kategori.ORGANISASI -> if (isDark) OrganisasiBgDark else OrganisasiBgLight
    }
}

@Composable
fun warningAmberColor(): Color =
    if (LocalSteventsDarkTheme.current) WarningDark else WarningLight

@Composable
fun warningAmberContainerColor(): Color =
    if (LocalSteventsDarkTheme.current) WarningBgDark else WarningBgLight

@Composable
fun accentColor(): Color =
    if (LocalSteventsDarkTheme.current) AccentDark else AccentLight

@Composable
fun successColor(): Color =
    if (LocalSteventsDarkTheme.current) SuccessDark else SuccessLight

@Composable
fun successContainerColor(): Color =
    if (LocalSteventsDarkTheme.current) SuccessContainerDark else SuccessContainerLight

@Composable
fun onSuccessContainerColor(): Color =
    if (LocalSteventsDarkTheme.current) OnSuccessContainerDark else OnSuccessContainerLight
