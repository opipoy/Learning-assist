package com.opipoy.learningassist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.tooling.preview.Preview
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

val cardOffset = 5.dp

@Composable
fun LessonsContainer(lessons: List<LessonData>, modifier: Modifier = Modifier) {

        LazyColumn(horizontalAlignment = Alignment.CenterHorizontally) {
            items(lessons.count()) { i ->
                Lesson(lessons[i])
            }
        }

}

@Composable
fun DismissBackground(bgColor:Color, iconSize: Int, progress: Float) {
    val color = when (progress) {
        // Red background for deletion
        1.0f -> Color.Transparent
        else -> bgColor
    }
    var componentSize by remember { mutableStateOf(IntSize.Zero) }
    Column(modifier= Modifier.fillMaxSize()
        .onGloballyPositioned {posNSize ->
            componentSize = posNSize.size
        }
        , horizontalAlignment = Alignment.Start) {
        var height: Int = componentSize.width

        Card(
            modifier = Modifier
                .width(progress.dp * (height/3))
                .fillMaxHeight()
                .padding(top=cardOffset, bottom=cardOffset),
            colors = CardDefaults.cardColors(containerColor = color)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    modifier = Modifier.width(iconSize.dp).height(iconSize.dp),
                    imageVector = Icons.Outlined.DateRange,
                    contentDescription = "Resquedual",
                    tint = Color.White,
                )
            }
        }
    }
}
@Composable
fun LessonSwipeBG(state: SwipeToDismissBoxState) {
    if (state.targetValue == SwipeToDismissBoxValue.StartToEnd) {
        var dismissBG = DarkColorScheme.secondary
        dismissBG = dismissBG.copy(blue = dismissBG.blue + 200)
        DismissBackground(dismissBG, 30, state.progress.absoluteValue)
    }
}

@Composable
fun Lesson(title: String, scheduleTime: LocalDateTime, duration: Int) {

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = {
            false
        },
        positionalThreshold = { 0.1f * it },
    )
    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            LessonSwipeBG(dismissState)
        },
        enableDismissFromStartToEnd = true,
        enableDismissFromEndToStart = false,
    ) {

        Card(
            colors= CardDefaults.cardColors(containerColor = DarkColorScheme.secondaryContainer),
            modifier = Modifier
                .padding(top = cardOffset, bottom = cardOffset)
        ) {
            Text(
                text =  "$title : " +
                        "${scheduleTime.toLocalDate()} at ${scheduleTime.toLocalTime().format(
                            DateTimeFormatter.ofPattern("HH:mm"))} " +
                        "for: $duration mins",
                modifier = Modifier.padding(10.dp)
            )
        }


    }
    }

@Composable
fun Lesson(data: LessonData) {
    Lesson(title = data.title, scheduleTime = data.date, duration = data.duration)
}