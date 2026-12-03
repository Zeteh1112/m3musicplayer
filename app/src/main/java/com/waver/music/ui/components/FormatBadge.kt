package com.waver.music.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AudioFormatTablet(format: String, modifier: Modifier = Modifier) {
    val (bg, fg, border) = when (format.uppercase()) {
        "FLAC" -> Triple(Color(0xFFFFD54F), Color(0xFF3E2700), Color(0xFFFFB300)) // Golden
        "WAV", "AIFF", "DSF", "DFF" -> Triple(Color(0xFF80DEEA), Color(0xFF00363D), Color(0xFF26C6DA)) // Cyan-Platinum
        "M4A", "ALAC" -> Triple(Color(0xFFFFAB91), Color(0xFF4E1500), Color(0xFFFF7043)) // Warm Coral
        "MP3" -> Triple(Color(0xFF90CAF9), Color(0xFF0D2554), Color(0xFF42A5F5)) // Electric Blue
        "OPUS", "OGG" -> Triple(Color(0xFFA5D6A7), Color(0xFF0A3818), Color(0xFF66BB6A)) // Emerald
        "AAC" -> Triple(Color(0xFFCE93D8), Color(0xFF38004C), Color(0xFFAB47BC)) // Orchid
        else -> Triple(Color(0xFFE0E0E0), Color(0xFF212121), Color(0xFFBDBDBD))
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Text(
            text = format.uppercase(),
            color = fg,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.sp,
                letterSpacing = 0.6.sp
            ),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}