package com.opipoy.learningassist.ui.comps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.opipoy.learningassist.ui.theme.DarkColorScheme

private val ChatBubbleShape = RoundedCornerShape(20.dp, 20.dp, 20.dp, 4.dp)
private val ChatBubbleShapeMe = RoundedCornerShape(20.dp, 20.dp, 4.dp, 20.dp)

data class Message(val message: String, val userMe: Boolean)
@Composable
fun MessageBubble(
    message: String,
    userMe: Boolean
) {
    val (bgColor,shape, arrangement) = if (userMe) {
        Triple(DarkColorScheme.primary, ChatBubbleShapeMe, Arrangement.End)
    } else {
        Triple(DarkColorScheme.secondary, ChatBubbleShape, Arrangement.Start)
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = arrangement) {
        Surface(color = bgColor, shape = shape, modifier = Modifier.padding(vertical = 5.dp)) {
            Text(message, modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp), style = MaterialTheme.typography.bodyMedium.copy())
        }
    }
}
@Composable
fun MessageBubble(message: Message) {
    MessageBubble(message.message, message.userMe)
}
@Preview(showBackground = true, widthDp = 375, heightDp = 812)
@Composable
fun ChatBubblePreview() {
    MessageBubble("hello", true)
}
