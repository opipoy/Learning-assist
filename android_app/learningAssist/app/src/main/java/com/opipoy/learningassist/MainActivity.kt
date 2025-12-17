package com.opipoy.learningassist

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.opipoy.learningassist.ui.theme.DarkColorScheme
import com.opipoy.learningassist.ui.theme.LearningAssistTheme
import java.time.LocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    LearningAssistTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = { Text("Testing For Now") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = DarkColorScheme.primaryContainer,
                        titleContentColor = DarkColorScheme.primary
                    )
                )
            },
            bottomBar = {
                NavBar()
            }
        )
        {
            HomeScreen(it)
        }
    }
}
class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { // This defines the root of your Compose UI
            App()
        }
    }
}


@Composable
fun HomeScreen(padding: PaddingValues) {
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
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(padding)) {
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
    App()
}
