package com.example.shoppinglistproject

import android.graphics.drawable.Icon
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButtonDefaults.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class ShoppingItem(val id:Int, var itemName:String, var quantity:Int, var isEditing: Boolean=false)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingListApp(){
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        var sItems by remember { mutableStateOf(listOf<ShoppingItem>()) }
        var showDialog by remember { mutableStateOf(false) }
        var itemName by remember { mutableStateOf("") }
        var itemNumber by remember { mutableStateOf("") }

        Column (modifier = Modifier.fillMaxSize().padding(innerPadding),
            verticalArrangement = Arrangement.Center
        ){
            Button(onClick = {showDialog=true},
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Add an item")
            }
            LazyColumn (
                modifier = Modifier.fillMaxSize().padding(16.dp)
            ){
                items(sItems){
                    item ->
                    if (item.isEditing){
                        shoppingItemEditor(item, onEditComplete = {
                            editedName,editedNumber ->
                            sItems = sItems.map { it.copy(isEditing = false) }
                            val editedItem = sItems.find { it.id == item.id }
                            editedItem?.let {
                                it.itemName = editedName
                                it.quantity = editedNumber
                            }
                        })
                    }
                    else{
                        ShoppingListItem(item= item, onEditClick = {
                            //finding out which item are editing
                            sItems = sItems.map { it.copy(isEditing = it.id == item.id) }
                        }, onDeleteClick = {sItems = sItems - item})
                    }
                }
            }
        }
        if (showDialog){
            AlertDialog(onDismissRequest = {showDialog=false},
                title = {Text("Add shopping item")},
                confirmButton = {
                    Row (modifier = Modifier.fillMaxWidth().padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween){
                        Button(onClick = {
                            if (itemName.isNotBlank())
                            {
                                val newItem = ShoppingItem(id = sItems.size+1,itemName=itemName, quantity = itemNumber.toInt())
                                sItems = sItems+newItem
                                showDialog=false
                                itemName=""
                            }

                        }) {
                            Text("Add")
                        }
                        Button(onClick = {showDialog=false}) {
                            Text("Cancel")
                        }
                    }
                },
                text = {
                    Column {
                        OutlinedTextField(value = itemName,
                            onValueChange = {itemName = it},
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().padding(8.dp),
                            label = {Text("Enter an item name:")}
                            )

                        OutlinedTextField(value = itemNumber,
                            onValueChange = {itemNumber = it},
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().padding(8.dp),
                            label = {Text("Enter the number of item:")}
                        )
                    }
                }
            )
        }
    }
}

@Composable
fun shoppingItemEditor(item: ShoppingItem,onEditComplete:(String,Int) -> Unit){
    var editedName by remember { mutableStateOf(item.itemName) }
    var editedNumber by remember { mutableStateOf(item.quantity.toString()) }
    var isEditing by remember { mutableStateOf(item.isEditing) }

    Row (modifier = Modifier.fillMaxWidth().background(Color.White),
       horizontalArrangement = Arrangement.SpaceEvenly )
    {
        Column {
            BasicTextField(
                value = editedName,
                onValueChange = {editedName = it},
                singleLine = true,
                modifier = Modifier.wrapContentSize().padding(8.dp)
            )
            BasicTextField(
                value = editedNumber,
                onValueChange = {editedNumber = it},
                singleLine = true,
                modifier = Modifier.wrapContentSize().padding(8.dp)
            )
        }
        Button(onClick = {
            isEditing = false
            onEditComplete(editedName,editedNumber.toIntOrNull() ?: 1)
        }) {
            Text("Save")
        }
    }
}

@Composable
fun ShoppingListItem(
    item: ShoppingItem,
    onEditClick : () -> Unit,
    onDeleteClick:() -> Unit
){
    Row (
        modifier = Modifier.fillMaxWidth().padding(8.dp).border(border = BorderStroke(2.dp, Color(0XFF018786)), shape = RoundedCornerShape(20)),
        horizontalArrangement = Arrangement.SpaceBetween

    ){
        Text(text = item.itemName, modifier = Modifier.padding(8.dp))
        Spacer(Modifier.padding(25.dp))
        Text(text = "Qty:${item.quantity}", modifier = Modifier.padding(8.dp))
        Row (modifier = Modifier.padding(8.dp)){
            IconButton(onClick = onEditClick) {
                Icon(imageVector = Icons.Default.Edit, contentDescription = null)
            }

            IconButton(onClick = onDeleteClick) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = null)
            }
        }
    }
}