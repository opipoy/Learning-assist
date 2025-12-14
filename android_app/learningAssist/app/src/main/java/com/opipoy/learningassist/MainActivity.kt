package com.opipoy.learningassist

import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent // <- Import this!
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.opipoy.learningassist.ui.theme.DarkColorScheme
import com.opipoy.learningassist.ui.theme.LearningAssistTheme
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.absoluteValue

class LessonData(
    val title: String,
    val duration: Int,
    val date: LocalDateTime
)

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
        LessonData("Navigation in Android", 45, LocalDateTime.now())
    )
    LessonsContainer(ls, Modifier.padding(10.dp))
}

@Composable
fun LessonsContainer(lessons: List<LessonData>, modifier: Modifier = Modifier) {

        LazyColumn(horizontalAlignment = Alignment.CenterHorizontally) {
            items(lessons.count()) { i ->
                Lesson(lessons[i])
                Lesson(lessons[i])
                Lesson(lessons[i])
            }
        }

}
@Composable
fun DismissBackground(targetValue: SwipeToDismissBoxValue, prog: Float) {
    val color = when (prog) {
        // Red background for deletion
        1.0f -> Color.Transparent
        else -> Color.Red
    }
    var componentSize by remember { mutableStateOf(IntSize.Zero) }
    Column(modifier= Modifier.fillMaxSize()
        .onGloballyPositioned {posNSize ->
            componentSize = posNSize.size
        }
        , horizontalAlignment = Alignment.End) {
        var height: Int = componentSize.width

        Card(
            modifier = Modifier
                .width(prog.dp * (height/3))
                .fillMaxHeight()
                .padding(top=10.dp, bottom=10.dp),
            colors = CardDefaults.cardColors(containerColor = color)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    modifier = Modifier.fillMaxHeight(0.5f).fillMaxWidth(0.5f),
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = "Resquedual",
                    tint = Color.White,
                )
            }
        }
    }
}
@Composable
fun Lesson(title: String, scheduleTime: LocalDateTime, duration: Int) {

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = {
            false
        },
        positionalThreshold = { 0.5f * it }
    )
    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            DismissBackground(dismissState.targetValue, dismissState.progress.absoluteValue)
        },
        enableDismissFromStartToEnd = true,
        enableDismissFromEndToStart = true,
        content = {
    Card(
        colors= CardDefaults.cardColors(containerColor = DarkColorScheme.primary),
        modifier = Modifier
            .padding(top = 10.dp, bottom = 10.dp)
    ) {
                Text(
                    text =  "$title : " +
                            "${scheduleTime.toLocalDate()} at ${scheduleTime.toLocalTime().format(
                                DateTimeFormatter.ofPattern("HH:mm"))} " +
                            "for: ${duration} mins",
                    modifier = Modifier.padding(10.dp)
                )
            }

    }
    )

}

@Composable
fun Lesson(data: LessonData) {
    Lesson(title = data.title, scheduleTime = data.date, duration = data.duration)
}

// 1. The @Composable function is your UI element

// 2. The @Preview function shows you the UI in the Design tab
@Preview(showBackground = true, widthDp = 320, heightDp = 500)
@Composable
fun GreetingPreview() {
    LearningAssistTheme {
        MyApp()
    }
}
