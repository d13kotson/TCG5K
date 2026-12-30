package com.example.tcg5k.cardapi

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import net.tcgdex.sdk.TCGdex
import net.tcgdex.sdk.models.CardResume
import net.tcgdex.sdk.models.SetResume

class CardAPI {
    val api = TCGdex("en")

    fun getSets(setter: (sets: Array<SetResume>?) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            setter(api.fetchSets())
        }
    }

    fun getSetCards(set: String): List<CardResume> {
        return api.fetchSet(set)?.cards ?: emptyList()
    }

    fun getPack(set: String, setter: (card: CardResume) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            val cards = getSetCards(set)
            for (i in 0..9) {
                setter(cards.random())
            }
        }
    }
}