package com.opipoy.learningassist.ui.comps

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TextField
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.opipoy.learningassist.ui.screens.ChatInterface
import com.opipoy.learningassist.ui.theme.DarkColorScheme

@Composable
private fun SendButton(onClick: () -> Unit){
    Card(shape = CircleShape, modifier = Modifier.size(60.dp), onClick = onClick) {
        Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxSize()) {
            Icon(Icons.AutoMirrored.Filled.Send, "send_icon")
        }
    }
}


@Composable
fun ChatBar(onClick: (String) -> Unit){
    var barValue by remember { mutableStateOf("")}
    fun clickButton(){
        if (barValue != ""){
            onClick(barValue)
        }
    }
    Row(horizontalArrangement = Arrangement.SpaceAround, modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
        OutlinedCard(modifier = Modifier.fillMaxWidth(0.75f).wrapContentWidth().height(60.dp),
            shape = CircleShape) {
            Row(horizontalArrangement = Arrangement.Start, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxSize()) {
                    BasicTextField(value=barValue, onValueChange = {barValue = it}, modifier = Modifier.padding(horizontal = 10.dp, vertical = 16.dp).fillMaxWidth().fillMaxHeight(0.7f), textStyle = MaterialTheme.typography.bodyLarge.copy())
            }
        }
        SendButton { clickButton(); barValue = "" }
    }
}

@Preview(showBackground = true, widthDp = 375, heightDp = 812)
@Composable
fun ChatInterfacePreview() {
    Surface(color = Color(1f, 0f, 0f)) {
        ChatBar({ Log.d("a", it)})
    }
}
