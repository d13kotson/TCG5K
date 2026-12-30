package com.example.tcg5k.components

import android.app.Activity
import android.content.Context
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.tcg5k.buyPack
import com.example.tcg5k.cardapi.CardAPI
import net.tcgdex.sdk.models.SetResume

@Composable
fun PackList(onSelect: (set: SetResume, context: Context, activity: Activity?) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    var sets = remember {mutableStateListOf<SetResume>()}
    val cardApi = CardAPI()
    cardApi.getSets(
        setter = {sets.addAll(it?.toList() ?: mutableStateListOf<SetResume>()) }
    )

    LazyColumn(
        verticalArrangement=Arrangement.spacedBy(16.dp),
        modifier=modifier
    ) {
        items(sets) { set ->
            Box(modifier=modifier.clickable{ onSelect(set, context, activity) }) {
                if (set.logo != null) {
                    AsyncImage(
                        model = "${set.logo}.png",
                        contentDescription = "",
                        modifier = modifier.height(50.dp),
                        contentScale = ContentScale.Fit
                    )
                }
                else {
                    Text(set.name)
                }
            }
        }
    }
}