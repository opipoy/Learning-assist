package com.opipoy.learningassist

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.opipoy.learningassist.ui.theme.LearningAssistTheme
import java.time.LocalDateTime

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { // This defines the root of your Compose UI

            LearningAssistTheme() { // Your theme wraps the whole app
                // A surface container using the 'background' color from the theme
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    MyApp()
                }
            }
        }
    }
}

@Composable
fun MyApp(modifier: Modifier = Modifier) {
    val ls = listOf(
        LessonData("Introduction to Compose",20,LocalDateTime.now()),
        LessonData("State Management", 30, LocalDateTime.now()),
        LessonData("Layouts and Modifiers", 20, LocalDateTime.now()),
        LessonData("Introduction to Compose",20,LocalDateTime.now()),
        LessonData("State Management", 30, LocalDateTime.now()),
        LessonData("Layouts and Modifiers", 20, LocalDateTime.now()),
        LessonData("Introduction to Compose",20,LocalDateTime.now()),
        LessonData("State Management", 30, LocalDateTime.now()),
        LessonData("Layouts and Modifiers", 20, LocalDateTime.now()),
        LessonData("Navigation in Android", 45, LocalDateTime.now())
    )
    Box() {
        Box(modifier = Modifier
            .padding(start=20.dp, end = 20.dp)
        )   {
        LessonsContainer(ls, Modifier.padding(10.dp))

    }
    }
}
@Preview(showBackground = true, widthDp = 320, heightDp = 500)
@Composable
fun MainActivityPreview() {
    LearningAssistTheme {
        MyApp()
    }
}
