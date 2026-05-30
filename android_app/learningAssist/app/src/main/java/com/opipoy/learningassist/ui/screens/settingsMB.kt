package com.opipoy.learningassist.ui.screens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent // <- Import this!
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.opipoy.learningassist.ui.theme.DarkColorScheme
// Import your theme file
import com.opipoy.learningassist.ui.theme.LearningAssistTheme


class ABC : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { // This defines the root of your Compose UI

            LearningAssistTheme() { // Your theme wraps the whole app
                // A surface container using the 'background' color from the theme
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    iMyApp()
                }
            }
        }
    }
}

@Composable
fun iMyApp(modifier: Modifier = Modifier, names: List<String> = listOf("Opipoy", "Android", "Bello", "Chello")) {
    LearningAssistTheme {
        Column(modifier = Modifier.padding(top = 40.dp)) {
            for (name in names) {
                iGreeting(name)
            }
        }
    }

}

// 1. The @Composable function is your UI element
@Composable
fun iGreeting(name: String, modifier: Modifier = Modifier) {
    val expand = remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkColorScheme.primary),
            modifier = Modifier
                .padding(start = 20.dp, end = 20.dp, bottom = 10.dp)
            ,
        ) {
            Column() {
                Row() {
                    Text(
                        text = "Hello $name!",
                        modifier = Modifier
                            .padding(20.dp)
                    )
                    OutlinedButton(
                        { expand.value = !expand.value },
                        modifier = Modifier.padding(top = 10.dp, end = 10.dp)
                    ) {
                        Text(
                            if (expand.value) "hello" else "jello",
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
                if (expand.value){
                        println(DarkColorScheme.background)
                        println("expanded")
                    Text("You Expanded Me!", Modifier.padding(10.dp))
                }
            }
        }
    }
}

// 2. The @Preview function shows you the UI in the Design tab
@Preview(showBackground = true, widthDp = 320, heightDp = 500)
@Composable
fun iGreetingPreview() {
    LearningAssistTheme {
        iMyApp()
    }
}
