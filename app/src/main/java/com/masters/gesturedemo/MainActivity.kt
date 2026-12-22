package com.masters.gesturedemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.masters.gesturedemo.ui.theme.GestureDemoTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.Alignment
import androidx.compose.material3.Text
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.foundation.gestures.detectDragGestures

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            GestureDemoTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    MainScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    PointerInputDrag(modifier)
}

@Composable
fun PointerInputDrag(modifier: Modifier = Modifier) {

    var xOffset by remember {
        mutableStateOf(0f)
    }

    var yOffset by remember {
        mutableStateOf(0f)
    }

    Box(modifier = modifier.fillMaxSize()) {

        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        xOffset.roundToInt(),
                        yOffset.roundToInt()
                    )
                }
                .size(100.dp)
                .background(Color.Blue)
                .pointerInput(Unit) {
                    detectDragGestures { change, distance ->
                        change.consume()

                        xOffset += distance.x
                        yOffset += distance.y
                    }
                }
        )
    }
}

@Composable
fun DragDemo(modifier: Modifier = Modifier) {

    var xOffset by remember {
        mutableStateOf(0f)
    }

    Box(modifier = modifier.fillMaxSize()) {

        Box(
            modifier = Modifier
                .offset {
                    IntOffset(xOffset.roundToInt(), 0)
                }
                .size(100.dp)
                .background(Color.Blue)
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { distance ->
                        xOffset += distance
                    }
                )
        )
    }
}

@Composable
fun TapPressDemo(modifier: Modifier = Modifier) {

    var textState by remember {
        mutableStateOf("Waiting...")
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .padding(10.dp)
                .size(100.dp)
                .background(Color.Blue)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            textState = "onPress Detected"
                        },
                        onDoubleTap = {
                            textState = "onDoubleTap Detected"
                        },
                        onLongPress = {
                            textState = "onLongPress Detected"
                        },
                        onTap = {
                            textState = "onTap Detected"
                        }
                    )
                }
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(textState)
    }
}

@Composable
fun ClickDemo(modifier: Modifier = Modifier) {
    var colorState by remember {
        mutableStateOf(true)
    }

    val bgColor = if (colorState) {
        Color.Blue
    } else {
        Color.DarkGray
    }

    Box(
        modifier = modifier
            .size(100.dp)
            .background(bgColor)
            .clickable {
                colorState = !colorState
            }
    )
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    GestureDemoTheme {
        MainScreen()
    }
}