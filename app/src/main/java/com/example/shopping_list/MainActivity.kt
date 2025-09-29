package com.example.shopping_list

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shopping_list.ui.theme.ShoppinglistTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShoppinglistTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color(210, 255, 255)
                ) { innerPadding ->
                    ShoppingListApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }

    data class Item(val name: String, val imageRes: Int)

    @Composable()
    fun ShoppingListApp(modifier: Modifier = Modifier) {
        val products = remember {
            mutableStateListOf(
                Item("Apple", R.drawable.apple),
                Item("Banana", R.drawable.banana),
                Item("Bread", R.drawable.bread),
            )
        }

        val shoppingList = remember {
            mutableStateListOf<Item>()
        }

        var newItemName by remember {
            mutableStateOf("")
        }

        var newItemImageRes by remember {
            mutableIntStateOf(R.drawable.ic_launcher_foreground)
        }

        ShoppingListScreen(
            products = products,
            shoppingList = shoppingList,
            newItemName = newItemName,
            newItemImageRes = newItemImageRes,
            onNewItemNameChange = { it ->
                newItemName = it
                val item = products.find { it.name.lowercase().startsWith(newItemName, ignoreCase = true) }
                newItemImageRes = item?.imageRes ?: R.drawable.ic_launcher_foreground
            },
            onAddItem = {
                val matchingItems = products.filter {
                    it.name.lowercase(Locale.getDefault())
                        .startsWith(newItemName.lowercase(Locale.getDefault()))
                }
                if (matchingItems.size == 1) {
                    shoppingList.add(matchingItems[0])
                    newItemName = ""
                    newItemImageRes = R.drawable.ic_launcher_foreground
                }
            },
            onRemoveItem = { item ->
                shoppingList.remove(item)
            },
            modifier = modifier
        )

    }

    @Composable()
    fun ShoppingListScreen(
        products: List<Item>,
        shoppingList: List<Item>,
        newItemName: String,
        newItemImageRes: Int,
        onNewItemNameChange: (String) -> Unit,
        onAddItem: () -> Unit,
        onRemoveItem: (Item) -> Unit,
        modifier: Modifier = Modifier
    ) {
        Column {
            ItemSelector(
                products = products,
                newItemName = newItemName,
                newItemImageRes = newItemImageRes,
                onNewItemNameChange = onNewItemNameChange,
                onAddItem = onAddItem,
                modifier = modifier.fillMaxWidth()
            )

            Spacer(
                modifier = Modifier.height(32.dp)
            )

            ItemList(
                shoppingList = shoppingList,
                onRemoveItem = onRemoveItem,
            )
        }
    }

    @Composable()
    fun ItemSelector(
        products: List<Item>,
        newItemName: String,
        newItemImageRes: Int,
        onNewItemNameChange: (String) -> Unit,
        onAddItem: () -> Unit,
        modifier: Modifier = Modifier
    ) {
        Row (
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = newItemName,
                onValueChange = onNewItemNameChange,
                label = { Text("New Item") },
                modifier = Modifier.weight(1f).padding(8.dp)
            )
            Button(
                onClick = onAddItem,
                modifier = Modifier.padding(8.dp, 10.dp, 8.dp, 0.dp)
            ) {
                Text("Add", fontSize = 20.sp)
            }
        }

        if (newItemName.isNotEmpty() && newItemImageRes != R.drawable.ic_launcher_foreground) {
            val matchingItems = products.filter {
                it.name.lowercase(Locale.getDefault())
                    .startsWith(newItemName.lowercase(Locale.getDefault()))
            }
            ItemSelectorPreviewRow(matchingItems = matchingItems)
        }
    }

    @Composable()
    fun ItemSelectorPreviewRow(
        matchingItems: List<Item>,
    ) {
        LazyColumn {
            items(matchingItems.size) { index ->
                val item = matchingItems[index]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painter = painterResource(id = item.imageRes),
                        contentDescription = item.name,
                        modifier = Modifier
                            .padding(8.dp)
                            .weight(0.5f)
                    )
                    Text(
                        text = item.name,
                        modifier = Modifier.weight(1f),
                        fontSize = 24.sp
                    )
                }
            }
        }
    }

    @Composable()
    fun ItemList(
        shoppingList: List<Item>,
        onRemoveItem: (Item) -> Unit,
    ) {
        LazyColumn {
            items(shoppingList.size) { index ->
                val item = shoppingList[index]
                Row(
                    modifier = Modifier
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = item.imageRes),
                        contentDescription = item.name,
                        modifier = Modifier
                            .padding(8.dp)
                            .weight(0.5f)
                    )
                    Text(
                        text = item.name,
                        modifier = Modifier.weight(1f),
                        fontSize = 24.sp
                    )
                    Button(
                        onClick = { onRemoveItem(item) },
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Text("Remove", fontSize = 20.sp)
                    }
                }
            }
        }
    }
}
