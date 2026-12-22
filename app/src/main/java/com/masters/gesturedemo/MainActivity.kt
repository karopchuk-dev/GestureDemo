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
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.gestures.rememberScrollableState
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.saveable.rememberSaveable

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

    val demos = listOf(
        "Click",
        "Tap Gestures",
        "Horizontal Drag",
        "Free Drag",
        "Vertical Scroll",
        "Image Scrolling",
        "MultiTouch"
    )

    var selected by rememberSaveable {
        mutableStateOf(0)
    }

    var expanded by remember {
        mutableStateOf(false)
    }

    var resetVersion by remember {
        mutableStateOf(0)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {

                Button(
                    onClick = {
                        expanded = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(demos[selected])
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = {
                        expanded = false
                    }
                ) {
                    demos.forEachIndexed { index, name ->
                        DropdownMenuItem(
                            text = {
                                Text(name)
                            },
                            onClick = {
                                selected = index
                                expanded = false
                            }
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    resetVersion++
                }
            ) {
                Text("Reset")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clipToBounds()
        ) {
            key(selected, resetVersion) {
                when (selected) {
                    0 -> ClickDemo()
                    1 -> TapPressDemo()
                    2 -> DragDemo()
                    3 -> PointerInputDrag()
                    4 -> ScrollableModifier()
                    5 -> ScrollModifiers()
                    else -> MultiTouchDemo()
                }
            }
        }
    }
}

@Composable
fun MultiTouchDemo(modifier: Modifier = Modifier) {

    var scale by remember {
        mutableStateOf(1f)
    }

    var angle by remember {
        mutableStateOf(0f)
    }

    var offset by remember {
        mutableStateOf(Offset.Zero)
    }

    val state = rememberTransformableState {
            scaleChange, offsetChange, rotationChange ->

        scale = (scale * scaleChange).coerceIn(0.3f, 5f)
        angle += rotationChange
        offset += offsetChange
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    rotationZ = angle,
                    translationX = offset.x,
                    translationY = offset.y
                )
                .transformable(state = state)
                .background(Color.Blue)
                .size(100.dp)
        )
    }
}

@Composable
fun ScrollModifiers(modifier: Modifier = Modifier) {

    Box(
        modifier = modifier
            .size(150.dp)
            .clipToBounds()
            .verticalScroll(rememberScrollState())
            .horizontalScroll(rememberScrollState())
    ) {
        Image(
            painter = painterResource(
                id = R.drawable.nature
            ),
            contentDescription = "Vacation photo",
            modifier = Modifier.size(360.dp, 270.dp),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun ScrollableModifier(modifier: Modifier = Modifier) {

    var offset by remember {
        mutableStateOf(0f)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .scrollable(
                orientation = Orientation.Vertical,
                state = rememberScrollableState { distance ->
                    offset += distance
                    distance
                }
            )
    ) {
        Box(
            modifier = Modifier
                .size(90.dp)
                .offset {
                    IntOffset(0, offset.roundToInt())
                }
                .background(Color.Red)
        )
    }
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