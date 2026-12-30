package com.example.tcg5k

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewModelScope
import coil3.compose.AsyncImage
import com.example.tcg5k.cardapi.CardAPI
import com.example.tcg5k.database.CardDB
import com.example.tcg5k.ui.theme.TCG5KTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


data class CardDex(
    val id: String,
    var obtained: Boolean = false,
    val image: String? = null
)

data class SetUiState(
    val cards: HashMap<String, CardDex> = hashMapOf<String, CardDex>(),
    val loading: Boolean = true
)


class SetViewModel(application: Application): AndroidViewModel(application) {
    private val setDao = CardDB.getDatabase(application).cardDao()
    val _setUiState = MutableStateFlow(SetUiState())
    val setUiState: StateFlow<SetUiState> = _setUiState.asStateFlow()

    fun getCards(setId: String?) {
        if (setId != null) {
            CoroutineScope(Dispatchers.IO).launch {
                val cardApi = CardAPI()
                val cards = cardApi.getSetCards(setId)
                val cardMap = hashMapOf<String, CardDex>()
                for (card in cards) {
                    cardMap[card.id] = CardDex(
                        id = card.id,
                        image = card.image
                    )
                }
                val obtained = setDao.getCardsForSet(setId)
                for (card in obtained) {
                    cardMap[card.id]?.obtained = true
                }
                _setUiState.value = SetUiState(
                    cards = cardMap,
                    loading = false
                )
            }
        }
    }
}

class ViewSet : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val setId = intent.getStringExtra("SET_ID")

        enableEdgeToEdge()
        setContent {
            TCG5KTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    DexView(innerPadding, setId)
                }
            }
        }
    }
}

@Composable
fun DexView(paddingValues: PaddingValues, setId: String?) {
    val viewModel: SetViewModel = viewModel()

    val state by viewModel.setUiState.collectAsState()
    LaunchedEffect(Unit) {
        viewModel.getCards(setId)
    }

    Column(modifier = Modifier.padding(paddingValues)) {
        when {
            !state.loading -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 128.dp)
                ) {
                    items(state.cards.values.toList()) { card ->
                        if (card.obtained) {
                            AsyncImage(
                                model = "${card.image}/low.webp",
                                contentDescription = "",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize().padding(5.dp)
                            )
                        } else {
                            Image(
                                painter = painterResource(R.drawable.card_back),
                                contentDescription = "",
                                modifier = Modifier.fillMaxSize().padding(5.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
