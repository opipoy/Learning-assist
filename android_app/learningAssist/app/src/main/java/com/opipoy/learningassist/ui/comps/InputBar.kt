package com.opipoy.learningassist.ui.comps

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.activity.result.ActivityResultLauncher
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults


var pickingFile by mutableStateOf(false)
@Composable
private fun SendButton(onClick: () -> Unit, isLoading: Boolean){
    Card(shape = CircleShape, modifier = Modifier.size(60.dp), onClick = onClick) {
        Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxSize()) {
            if (!isLoading)
                Icon(Icons.AutoMirrored.Filled.Send, "send_icon")
            else
                Icon(Icons.Default.Autorenew, "loading")
        }
    }
}

@Composable
private fun AddFileButton(onClick: (Uri) -> Unit){
    val pdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = result.data?.data ?: return@rememberLauncherForActivityResult
            onClick(uri)
            pickingFile = false
        }
    }

    fun pickFile(){
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/pdf"
        }

        pdfLauncher.launch(intent)
    }
    Card(modifier = Modifier.size(60.dp), onClick = {pickFile()}, shape = CircleShape, colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surface) ) {
        Icon(Icons.Default.Add, "add_file", modifier = Modifier.padding(10.dp).fillMaxSize())
    }

}


@Composable
fun ChatBar(onClick: (String) -> Unit, isLoading: Boolean, fileSharing:Boolean = false, shareFunc: (uri: Uri) -> Unit = {}){
    var barValue by remember { mutableStateOf("") }
    fun clickButton(){
        if (!isLoading){
            if (barValue != ""){
                onClick(barValue)
            }
        }
    }
    fun shareWrapper(uri: Uri){
        pickingFile = true
        shareFunc(uri)
    }
    Row(horizontalArrangement = Arrangement.SpaceAround, modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
        OutlinedCard(modifier = Modifier.fillMaxWidth(0.75f).wrapContentWidth().heightIn(60.dp),
            shape = RoundedCornerShape(28.dp)) {
            Row(
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 60.dp) // default height
                    .wrapContentHeight() // expands with content
            ) {
                if (fileSharing) AddFileButton({ uri -> shareWrapper(uri) })
                BasicTextField(
                    value = barValue,
                    onValueChange = { barValue = it },
                    modifier = Modifier
                        .padding(horizontal = 10.dp, vertical = 16.dp)
                        .fillMaxWidth(),
                    textStyle = MaterialTheme.typography.bodyLarge.copy()
                )
            }
        }
        SendButton({ clickButton(); barValue = ""}, isLoading)
    }
}

@Preview(showBackground = true, widthDp = 375, heightDp = 812)
@Composable
fun ChatInterfacePreview() {
    Surface(color = Color(1f, 0f, 0f)) {
        ChatBar({ Log.d("a", it)}, false, true)
    }
}
