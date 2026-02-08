package com.example.peoplenotes.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import com.example.peoplenotes.ui.theme.CharcoalFaint
import com.example.peoplenotes.ui.theme.Cream
import com.example.peoplenotes.ui.theme.WarmGray50

@Composable
fun DateSeparator(
    dateText: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        HorizontalDivider(color = WarmGray50)
        Text(
            text = dateText,
            style = MaterialTheme.typography.labelMedium,
            color = CharcoalFaint,
            modifier = Modifier
                .drawBehind {
                    drawRect(
                        color = Cream,
                        topLeft = Offset(-8.dp.toPx(), 0f),
                        size = Size(size.width + 16.dp.toPx(), size.height),
                    )
                }
                .padding(horizontal = 8.dp),
        )
    }
}
