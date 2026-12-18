package com.licham.viet.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.licham.viet.data.AppRepository
import com.licham.viet.data.TuViGiaEngine
import com.licham.viet.ui.theme.CoralAlert
import java.time.LocalDate

/**
- Thẻ "Lời khuyên từ Tử Vi Gia": lời khuyên trong ngày + ô nhập để hỏi thêm.
- Trả lời theo từ khóa (hướng 1), không gọi mạng.
 */
@Composable
fun TuViGiaCard(
    repository: AppRepository,
    modifier: Modifier = Modifier,
    date: LocalDate = LocalDate.now()
) {
    val profile = repository.userProfile
    val birthYear = profile.birthDate?.year ?: 0
    val advice = remember(date, birthYear, profile.isMale, profile.name) {
        TuViGiaEngine.dailyAdvice(date, profile.name, birthYear, profile.isMale)
    }

    var input by remember { mutableStateOf("") }
    val chat = remember { mutableStateListOf<Pair<String, String>>() }

    fun ask(question: String) {
        val q = question.trim()
        if (q.isEmpty()) return
        val a = TuViGiaEngine.answer(q, date, profile.name, birthYear, profile.isMale)
        chat.add(q to a)
        while (chat.size > 6) chat.removeAt(0)
        input = ""
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CoralAlert, modifier = Modifier.size(22.dp))
                Spacer(Modifier.padding(start = 8.dp))
                Text("Lời khuyên từ ${TuViGiaEngine.NAME}", style = MaterialTheme.typography.titleMedium)
            }
            Text(advice, style = MaterialTheme.typography.bodyMedium)

            Text(
                "Hỏi thêm ${TuViGiaEngine.NAME}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(TuViGiaEngine.quickQuestions) { q ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { ask(q) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(q, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            chat.forEach { (q, a) ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 280.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(q, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(a, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    placeholder = { Text("Hỏi về tình duyên, công việc, tài lộc...") },
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { ask(input) })
                )
                IconButton(onClick = { ask(input) }, enabled = input.isNotBlank()) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Gửi câu hỏi", tint = CoralAlert)
                }
            }

            if (chat.isNotEmpty()) {
                TextButton(onClick = { chat.clear() }) { Text("Xóa cuộc trò chuyện") }
            } else {
                Spacer(Modifier.height(0.dp))
            }
        }
    }
}
