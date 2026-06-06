package com.opipoy.learningassist.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.opipoy.learningassist.ui.comps.LessonData
import com.opipoy.learningassist.ui.comps.LessonsContainer
import java.time.LocalDateTime

@Composable
fun Events(padding: PaddingValues) {
    val ls = listOf(
        LessonData("Introduction to Compose", 20, LocalDateTime.now()),
        LessonData("State Management", 30, LocalDateTime.now()),
        LessonData("Layouts and Modifiers", 20, LocalDateTime.now()),
        LessonData("Introduction to Compose", 20, LocalDateTime.now()),
        LessonData("State Management", 30, LocalDateTime.now()),
        LessonData("Layouts and Modifiers", 20, LocalDateTime.now()),
        LessonData("Introduction to Compose", 20, LocalDateTime.now()),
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
