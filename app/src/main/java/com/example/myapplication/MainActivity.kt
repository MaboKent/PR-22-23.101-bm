package com.example.myapplication
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Card
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class Status { CELL_OPEN, CELL_CLOSE, CELL_DELETE }

data class CardModel(
    val id: Int,
    val imageRes: String,
    var status: MutableState<Status> = mutableStateOf(Status.CELL_CLOSE)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MemoryGameScreen()
        }
    }
}

@Composable
fun MemoryGameScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val cards = remember {
        val list = mutableListOf<CardModel>()
        for (i in 0 until 18) {
            val imgName = "animal$i"
            list.add(CardModel(i, imgName))
            list.add(CardModel(i, imgName))
        }
        list.shuffle()
        list
    }

    var firstSelected by remember { mutableStateOf<Int?>(null) }
    var isProcessing by remember { mutableStateOf(false) }

    LazyVerticalGrid(
        columns = GridCells.Fixed(6),
        contentPadding = PaddingValues(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(cards.size) { index ->
            val card = cards[index]
            val resId = context.resources.getIdentifier(card.imageRes, "drawable", context.packageName)

            Card(
                modifier = Modifier
                    .padding(4.dp)
                    .aspectRatio(1f)
                    .clickable(enabled = !isProcessing && card.status.value == Status.CELL_CLOSE) {
                        scope.launch {
                            card.status.value = Status.CELL_OPEN

                            if (firstSelected == null) {
                                firstSelected = index
                            } else {
                                isProcessing = true
                                val firstIndex = firstSelected!!
                                delay(1000)

                                if (cards[firstIndex].id == cards[index].id) {
                                    cards[firstIndex].status.value = Status.CELL_DELETE
                                    cards[index].status.value = Status.CELL_DELETE
                                } else {
                                    cards[firstIndex].status.value = Status.CELL_CLOSE
                                    cards[index].status.value = Status.CELL_CLOSE
                                }

                                firstSelected = null
                                isProcessing = false

                                if (cards.none { it.status.value == Status.CELL_CLOSE }) {
                                    Toast.makeText(context, "Игра закончена", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    }
            ) {
                when (card.status.value) {
                    Status.CELL_OPEN -> {
                        Image(painter = painterResource(id = resId), contentDescription = null)
                    }
                    Status.CELL_CLOSE -> {
                        Image(painter = painterResource(id = context.resources.getIdentifier("close", "drawable", context.packageName)), contentDescription = null)
                    }
                    Status.CELL_DELETE -> {
                    }
                }
            }
        }
    }
}