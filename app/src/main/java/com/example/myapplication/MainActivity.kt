package com.example.myapplication

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlin.random.Random

data class Cart(
    val products: List<Product>
)

data class Product(
    val id: Int,
    val name: String,
    val price: Int
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ShoppingCartScreen()
        }
    }

    @Composable
    fun ShoppingCartScreen() {
        val context = LocalContext.current

        var products by remember {
            mutableStateOf(
                listOf(
                    Product(0, "Товар #1", 100),
                    Product(1, "Товар #2", 150),
                    Product(2, "Товар #3", 56)
                )
            )
        }

        // Вычисляемые состояния (всегда актуальны, без ручного += или ++)
        val totalSum = products.sumOf { it.price }
        val productSize = products.size

        Column(modifier = Modifier.padding(16.dp)) {
            for (product in products) {
                Text(text = "${product.name} - ${product.price} рублей")
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(text = "Товаров на сумму: $totalSum рублей")

            AddProductSection(
                onAdd = {
                    // Сохраняем старую сумму ДО добавления товара
                    val oldSum = products.sumOf { it.price }

                    // Создаем новый список с добавленным товаром
                    val newProducts = products + Product(
                        id = products.size,
                        name = "Товар #${products.size + 1}",
                        price = Random.nextInt(0, 100)
                    )

                    // Вычисляем новую сумму ПОСЛЕ добавления
                    val newSum = newProducts.sumOf { it.price }

                    // Обновляем состояние
                    products = newProducts

                    // Показываем Toast ТОЛЬКО если мы ПЕРЕСЕКЛИ порог 500
                    // (было <= 500, стало > 500)
                    if (oldSum <= 500 && newSum > 500) {
                        Toast.makeText(context, "Доставка бесплатная!", Toast.LENGTH_SHORT).show()
                    }
                }
            )

            RemoveProductSection(
                onRemove = {
                    if (products.isNotEmpty()) {
                        products = products.dropLast(1)
                    }
                },
                isVisible = productSize > 0
            )
        }
    }

    @Composable
    fun AddProductSection(
        onAdd: () -> Unit
    ) {
        Button(onClick = onAdd) {
            Text(text = "Добавить товар")
        }
    }

    @Composable
    fun RemoveProductSection(
        onRemove: () -> Unit,
        isVisible: Boolean
    ) {
        if (isVisible) {
            Button(onClick = onRemove) {
                Text(text = "Удалить товар")
            }
        }
    }
}