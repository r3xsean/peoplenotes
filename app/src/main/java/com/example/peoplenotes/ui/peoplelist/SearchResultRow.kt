package com.example.peoplenotes.ui.peoplelist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.peoplenotes.data.SearchResult
import com.example.peoplenotes.data.SourceType
import com.example.peoplenotes.ui.components.TagChip
import com.example.peoplenotes.ui.theme.CharcoalLight
import com.example.peoplenotes.ui.theme.WarmGray50

@Composable
fun SearchResultRow(
    result: SearchResult,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = result.personName,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (result.sourceType != SourceType.PERSON_NAME) {
                Spacer(modifier = Modifier.width(8.dp))
                TagChip(
                    label = when (result.sourceType) {
                        SourceType.PINNED_FACT -> "Pinned"
                        SourceType.TIMELINE_ENTRY -> "Timeline"
                        else -> ""
                    },
                )
            }
        }
        if (result.sourceType != SourceType.PERSON_NAME) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = result.matchText,
                style = MaterialTheme.typography.bodyMedium,
                color = CharcoalLight,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = WarmGray50, thickness = 0.5.dp)
    }
}
