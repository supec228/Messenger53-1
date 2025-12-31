package com.example.messenger53_1_supess.ui.theme

import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

val icMainGrey = Color(0xFFC7C7C7)

val icMainSelected = Color(0xFF5A7863)

val btnMainGreen: ButtonColors
    @Composable
    get() = buttonColors(
        containerColor = Color(0xFF5A7863),
        contentColor = Color.White,
        disabledContainerColor = Color(0xFF434343),
        disabledContentColor = Color(0xFFF9F9F9))

val bgGrey = Color(0xFF5A7863)

val bgItemCurUser = Color(0xFF919191)

val bgItemSendUser = Color(0xFF797878)

val bgGreyStatusBar = 0xFF6650a4.toInt()

val bgGreyDark = Color(0xFF3D3D3D)

val brGreenLightBorder = Color(0xFF90AB8B)

val brGreyLightBorder = Color(0xFF616060)

val txtIcMainGrey = Color(0xFFC7C7C7)

val txtIcMainSelected = Color(0xFFEBF4DD)

val txtMainWhite= Color(0xFFF9F9F9)

val txtMainSelected = Color(0xFF5A7863)
