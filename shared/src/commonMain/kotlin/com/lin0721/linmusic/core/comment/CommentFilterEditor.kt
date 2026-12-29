package com.lin0721.linmusic.core.comment

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.lin0721.linmusic.core.i18n.S
import kotlinx.coroutines.launch
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@Composable
private fun Label(text: String, color: Color, click: (() -> Unit)? = null) {
    BasicText(text, if (click == null) Modifier else Modifier.clickable(onClick = click).padding(10.dp),
        style = TextStyle(color = color, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium))
}

@Composable
fun CommentFilterStore.FilterEditor(fg: Color, bg: Color, accent: Color) {
    val c = S.social.comment
    var open by remember { mutableStateOf(false) }
    Label(c.filterLabel, accent) { open = true }
    if (!open) return
    val initial = options.collectAsState(null).value ?: return
    val scope = rememberCoroutineScope()
    var words by remember { mutableStateOf(initial.words.joinToString("\n")) }
    var removed by remember { mutableStateOf(emptySet<String>()) }
    var failed by remember { mutableStateOf(false) }
    Dialog(onDismissRequest = { open = false }) {
        Column(
            Modifier.widthIn(max = 430.dp).background(bg, RoundedCornerShape(18.dp))
                .verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Label(c.filterWords, fg)
            BasicTextField(
                value = words,
                onValueChange = { words = it.take(4096) },
                modifier = Modifier.fillMaxWidth().border(1.dp, fg.copy(alpha = .4f), RoundedCornerShape(8.dp)).padding(12.dp),
                textStyle = TextStyle(color = fg, fontSize = 15.sp, lineHeight = 21.sp),
                cursorBrush = SolidColor(fg),
                minLines = 3,
                maxLines = 6
            )
            Label(c.filterAuthors, fg)
            val authors = initial.authors - removed
            authors.forEach { (id, name) ->
                Label(name + " · " + id.substringBefore(':') + " ×", accent) { removed = removed + id }
            }
            if (authors.isEmpty()) Label(c.noBlockedAuthors, fg)
            if (failed) Label(c.filterSaveFailed, fg)
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                Label(S.common.cancel, fg) { open = false }
                Label(S.common.save, accent) {
                    scope.launch {
                        try {
                            save(words, removed)
                            open = false
                        } catch (_: java.io.IOException) {
                            failed = true
                        }
                    }
                }
            }
        }
    }
}
