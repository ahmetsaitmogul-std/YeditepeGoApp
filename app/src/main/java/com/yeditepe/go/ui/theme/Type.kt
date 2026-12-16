package com.yeditepe.go.ui.theme

import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.yeditepe.go.R

@OptIn(ExperimentalTextApi::class)
private fun urbanist(weight: FontWeight) = Font(
    R.font.urbanist,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

val Urbanist = FontFamily(
    urbanist(FontWeight.SemiBold),
    urbanist(FontWeight.Bold),
    urbanist(FontWeight.ExtraBold),
    urbanist(FontWeight.Black),
)

private fun style(size: Int, weight: FontWeight) = TextStyle(
    fontFamily = Urbanist,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = 1.2.em,
)

val Black40 = style(40, FontWeight.Black)
val Black24 = style(24, FontWeight.Black)
val Black15 = style(15, FontWeight.Black)
val ExtraBold28 = style(28, FontWeight.ExtraBold)
val Bold28 = style(28, FontWeight.Bold)
val ExtraBold20 = style(20, FontWeight.ExtraBold)
val ExtraBold17 = style(17, FontWeight.ExtraBold)
val Bold17 = style(17, FontWeight.Bold)
val SemiBold17 = style(17, FontWeight.SemiBold)
val Bold15 = style(15, FontWeight.Bold)

val FuzzyBubbles = FontFamily(Font(R.font.fuzzy_bubbles_bold, FontWeight.Bold))

val CardTitle = TextStyle(fontFamily = FuzzyBubbles, fontWeight = FontWeight.Bold, fontSize = 20.sp)
val CardText = TextStyle(fontFamily = FuzzyBubbles, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 1.25.em)
