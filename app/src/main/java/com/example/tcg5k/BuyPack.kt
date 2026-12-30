package com.example.tcg5k

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.tcg5k.ui.theme.TCG5KTheme
import com.example.tcg5k.cardapi.CardAPI
import com.example.tcg5k.components.PackList
import com.example.tcg5k.stepsapi.StepsAPI
import net.tcgdex.sdk.models.SetResume

class BuyPack : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TCG5KTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        PurchaseScreen()
                    }
                }
            }
        }
    }
}

@Composable
fun PurchaseScreen() {
    var steps = remember { mutableStateOf<Long>(0) }
    var formattedSteps = remember { mutableStateOf<String>("") }
    val stepsApi = StepsAPI(LocalActivity.current)
    stepsApi.getAvailableSteps(
        LocalContext.current,
        stepSetter = {steps.value = it},
        formattedSetter = {formattedSteps.value = it}
    )

    Column(modifier = Modifier.padding(20.dp)) {
        Text(text=formattedSteps.value)
        PackList({ set, context, activity -> buyPack(steps.value, set, context, activity) })
    }
}

fun buyPack(steps: Long, set: SetResume, context: Context, activity: Activity?) {
    if (steps >= 5000) {
        val stepsApi = StepsAPI(activity)
        stepsApi.buyPack()
        val intent = Intent(context, OpenPack::class.java).apply {
            putExtra("SET_ID", set.id)
        }
        context.startActivity(intent)
    }
}
