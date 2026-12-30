package com.example.tcg5k

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector2D
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.draggable2D
import androidx.compose.foundation.gestures.rememberDraggable2DState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import androidx.compose.ui.zIndex
import coil3.compose.AsyncImage
import com.example.tcg5k.cardapi.CardAPI
import com.example.tcg5k.database.CardDB
import com.example.tcg5k.ui.theme.TCG5KTheme
import kotlinx.coroutines.launch
import net.tcgdex.sdk.models.CardResume
import kotlin.math.hypot

class OpenPack : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val setId = intent.getStringExtra("SET_ID")

        enableEdgeToEdge()
        setContent {
            TCG5KTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Pack(innerPadding, setId)
                }
            }
        }
    }
}

@Composable
fun Pack(innerPadding: PaddingValues, set: String?) {
    val cardDao = CardDB.getDatabase(LocalContext.current).cardDao()

    val cardApi = CardAPI()
    var pack = remember { mutableStateListOf<CardResume>() }
    val offset = remember { mutableStateListOf<Animatable<Offset, AnimationVector2D>>() }

    if (set != null && pack.isEmpty()) cardApi.getPack(set, {
        pack.add(it)
        offset.add(Animatable(Offset.Zero, Offset.VectorConverter))
        cardDao.addCard(it.id, set)
    })
    var activeIndex = 0

    val context = LocalContext.current

    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    if (pack.isNotEmpty()) {
        BoxWithConstraints(modifier = Modifier.padding(innerPadding)) {
            val thresholdPx = with(density) { 140.dp.toPx() }
            val containerW = constraints.maxWidth.toFloat()
            val containerH = constraints.maxHeight.toFloat()

            var z = 10

            pack.forEachIndexed { i, card ->
                val dragState = rememberDraggable2DState { delta ->
                    scope.launch {
                        offset[i].snapTo(offset[i].value.plus(delta))
                    }
                }

                Box(
                    modifier = Modifier
                        .offset { offset[i].value.round() }
                        .zIndex(z--.toFloat())
                        .draggable2D(
                            state = dragState,
                            onDragStopped = { velocity ->
                                val current = offset[i].value
                                val distance = hypot(current.x, current.y)

                                scope.launch {
                                    if (distance >= thresholdPx) {
                                        val dir = current / distance
                                        val exitDistance = hypot(containerW, containerH)
                                        val target = dir * exitDistance
                                        activeIndex++
                                        if (activeIndex == pack.size) {
                                            val intent =
                                                Intent(context, MainActivity::class.java)
                                            context.startActivity(intent)
                                        }

                                        offset[i].animateTo(
                                            targetValue = target,
                                            animationSpec = tween(durationMillis = 220),
                                            initialVelocity = Offset(velocity.x, velocity.y)
                                        )
                                    } else {
                                        offset[i].animateTo(
                                            targetValue = Offset.Zero,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                stiffness = Spring.StiffnessMediumLow
                                            ),
                                            initialVelocity = Offset(velocity.x, velocity.y)
                                        )
                                    }
                                }
                            }
                        )
                ) {
                    AsyncImage(
                        model = "${card.image}/high.webp",
                        contentDescription = "",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}
