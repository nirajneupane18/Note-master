package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.i18n.UiStrings
import com.example.data.model.HighlightKind
import com.example.data.model.PaperStyle
import com.example.engine.NlpStudyEngine
import com.example.ui.theme.HighlightDateBg
import com.example.ui.theme.HighlightDefinitionBg
import com.example.ui.theme.HighlightFactBg
import com.example.ui.theme.HighlightFormulaBg
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PaperCream
import com.example.ui.theme.PaperInk
import com.example.ui.theme.PaperMarginRed
import com.example.ui.theme.PaperRuledBlue
import com.example.ui.theme.PaperSecondaryInk
import com.example.ui.theme.PaperWhite
import com.example.ui.theme.PlayfairSerifFamily

/**
 * Print-Style Study Page Viewer:
 * Supports Clean Computer-Print White Page OR Classic Ruled Lined Notebook Page
 * with real-time Auto-Highlighter (Definitions, Formulas, Laws, Dates).
 */
@Composable
fun PaperPageCanvas(
    title: String,
    subject: String,
    content: String,
    summary: String,
    paperStyle: PaperStyle,
    modifier: Modifier = Modifier
) {
    val lines = remember(content) { content.lines() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(if (paperStyle == PaperStyle.WHITE_PRINT) PaperWhite else PaperCream)
            .border(1.dp, Color(0xFFD6D3C9), RoundedCornerShape(14.dp))
    ) {
        if (paperStyle == PaperStyle.RULED_LINED) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val step = 28.dp.toPx()
                var y = 64.dp.toPx()
                while (y < size.height - 16.dp.toPx()) {
                    drawLine(
                        color = PaperRuledBlue.copy(alpha = 0.65f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                    y += step
                }
                val marginX = 44.dp.toPx()
                drawLine(
                    color = PaperMarginRed.copy(alpha = 0.65f),
                    start = Offset(marginX, 0f),
                    end = Offset(marginX, size.height),
                    strokeWidth = 1.5.dp.toPx()
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = if (paperStyle == PaperStyle.RULED_LINED) 54.dp else 22.dp,
                    end = 20.dp,
                    top = 20.dp,
                    bottom = 24.dp
                )
        ) {
            Text(
                text = subject.uppercase(),
                color = PaperSecondaryInk,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                fontFamily = PlayfairSerifFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 28.sp,
                color = PaperInk
            )
            Spacer(modifier = Modifier.height(14.dp))

            lines.forEach { rawLine ->
                if (rawLine.isBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                } else {
                    val annotated = remember(rawLine) {
                        buildAnnotatedString {
                            val segs = NlpStudyEngine.autoHighlightLine(rawLine)
                            segs.forEach { seg ->
                                val style = when (seg.kind) {
                                    HighlightKind.DEFINITION -> SpanStyle(
                                        background = HighlightDefinitionBg,
                                        fontWeight = FontWeight.SemiBold,
                                        color = PaperInk
                                    )
                                    HighlightKind.FORMULA -> SpanStyle(
                                        background = HighlightFormulaBg,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0C4A6E)
                                    )
                                    HighlightKind.FACT_LAW -> SpanStyle(
                                        background = HighlightFactBg,
                                        fontWeight = FontWeight.Medium,
                                        color = PaperInk
                                    )
                                    HighlightKind.DATE_FIGURE -> SpanStyle(
                                        background = HighlightDateBg,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF4C1D95)
                                    )
                                    HighlightKind.NORMAL -> SpanStyle(color = PaperInk)
                                }
                                withStyle(style) { append(seg.text) }
                            }
                        }
                    }
                    Text(
                        text = annotated,
                        fontFamily = PlayfairSerifFamily,
                        fontSize = 15.5.sp,
                        lineHeight = 28.sp,
                        color = PaperInk
                    )
                }
            }

            if (summary.isNotBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFEEF2FF))
                        .border(1.dp, Color(0xFFC7D2FE), RoundedCornerShape(10.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "AI QUICK SUMMARY",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF3730A3),
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = summary,
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp,
                        color = PaperInk
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AutoHighlightLegend(strings: UiStrings, modifier: Modifier = Modifier) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        LegendChip(HighlightDefinitionBg, strings.legendDef)
        LegendChip(HighlightFormulaBg, strings.legendFormula)
        LegendChip(HighlightFactBg, strings.legendLaw)
        LegendChip(HighlightDateBg, strings.legendDate)
    }
}

@Composable
private fun LegendChip(swatch: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0x22FFFFFF))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(swatch.copy(alpha = 1f))
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, fontSize = 11.5.sp, color = Color.White)
    }
}
