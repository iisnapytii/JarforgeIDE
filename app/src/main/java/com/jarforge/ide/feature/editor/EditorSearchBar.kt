package com.jarforge.ide.feature.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.jarforge.ide.ui.theme.JarforgeColors

/** Compact, file-local search controls. */
@Composable
fun EditorSearchBar(
    query: String,
    currentIndex: Int,
    matchCount: Int,
    onQueryChange: (String) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(JarforgeColors.Panel)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.weight(1f),
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium,
            placeholder = { Text("Find in file") },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
        )
        Text(
            text = if (matchCount == 0 || currentIndex !in 0 until matchCount) {
                "0 / $matchCount"
            } else {
                "${currentIndex + 1} / $matchCount"
            },
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        TextButton(
            onClick = onPrevious,
            enabled = matchCount > 0,
            modifier = Modifier.focusProperties { canFocus = false }
        ) { Text("↑") }
        TextButton(
            onClick = onNext,
            enabled = matchCount > 0,
            modifier = Modifier.focusProperties { canFocus = false }
        ) { Text("↓") }
        TextButton(
            onClick = onClose,
            modifier = Modifier.focusProperties { canFocus = false }
        ) { Text("×") }
    }
}
