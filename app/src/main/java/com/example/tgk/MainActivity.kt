package com.example.tgk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.tgk.model.Product
import com.example.tgk.ui.theme.TGKTheme
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.toObject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
        setContent {
            TGKTheme {
                ProductApp()
            }
        }
    }
}

@Composable
fun ProductApp() {
    var products by remember { mutableStateOf(listOf<Product>()) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }

    val db = FirebaseFirestore.getInstance()
    val productsRef = db.collection("products")

    DisposableEffect(Unit) {
        val listener = productsRef.addSnapshotListener { snapshot, _ ->
            val list = snapshot?.documents?.mapNotNull { doc ->
                doc.toObject<Product>()?.copy(id = doc.id)
            } ?: emptyList()
            products = list
        }
        onDispose { listener.remove() }
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("QUẢN LÝ SẢN PHẨM", fontSize = 24.sp,
            modifier = Modifier.padding(top = 25.dp)
                                .align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(16.dp))

        AddProductForm(productsRef)

        Spacer(modifier = Modifier.height(16.dp))

        Text("DANH SÁCH (${products.size})", fontSize = 18.sp)

        LazyColumn {
            items(products) { product ->
                ProductRow(product, productsRef, onEdit = { editingProduct = product })
                Divider()
            }
        }
    }

    if (editingProduct != null) {
        EditProductDialog(editingProduct!!, productsRef) {
            editingProduct = null
        }
    }
}

@Composable
fun AddProductForm(productsRef: com.google.firebase.firestore.CollectionReference) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }

    Card {
        Column(modifier = Modifier.padding(16.dp)) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text("Tên sản phẩm") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                placeholder = { Text("Loại sản phẩm") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = price,
                onValueChange = { price = it },
                placeholder = { Text("Giá sản phẩm") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {
                    val priceLong = price.toLongOrNull()
                    if (name.isNotBlank() && category.isNotBlank() && priceLong != null) {
                        val product = mapOf(
                            "name" to name,
                            "category" to category,
                            "price" to priceLong
                        )
                        productsRef.add(product)
                        name = ""
                        category = ""
                        price = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("THÊM SẢN PHẨM")
            }
        }
    }
}

@Composable
fun ProductRow(
    product: Product,
    productsRef: com.google.firebase.firestore.CollectionReference,
    onEdit: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(product.name, fontSize = 18.sp)
            Text("Loại: ${product.category}")
            Text("${formatPrice(product.price)}")
        }
        Row {
            Button(onClick = onEdit) { Text("SỬA") }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = { productsRef.document(product.id).delete() }) { Text("XÓA") }
        }
    }
}

@Composable
fun EditProductDialog(
    product: Product,
    productsRef: com.google.firebase.firestore.CollectionReference,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(product.name) }
    var category by remember { mutableStateOf(product.category) }
    var price by remember { mutableStateOf(product.price.toString()) }

    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.padding(16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("SỬA SẢN PHẨM", fontSize = 20.sp)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("Tên sản phẩm") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    placeholder = { Text("Loại sản phẩm") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    placeholder = { Text("Giá sản phẩm") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("HỦY") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val priceLong = price.toLongOrNull()
                            if (name.isNotBlank() && category.isNotBlank() && priceLong != null) {
                                productsRef.document(product.id).update(
                                    mapOf(
                                        "name" to name,
                                        "category" to category,
                                        "price" to priceLong
                                    )
                                )
                                onDismiss()
                            }
                        }
                    ) { Text("LƯU") }
                }
            }
        }
    }
}

fun formatPrice(price: Long): String = String.format("%,d VNĐ", price)