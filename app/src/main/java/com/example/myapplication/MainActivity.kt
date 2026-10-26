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

// Исходные модели данных из условия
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

        // Храним состояние всей корзины
        var cart by remember {
            mutableStateOf(
                Cart(
                    listOf(
                        Product(0, "Товар #1", 100),
                        Product(1, "Товар #2", 150),
                        Product(2, "Товар #3", 56)
                    )
                )
            )
        }

        // Вычисляемые состояния на основе текущего списка продуктов в корзине
        val products = cart.products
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
                    val oldSum = totalSum

                    // Создаём новый продукт
                    val newProduct = Product(
                        id = productSize,
                        name = "Товар #${productSize + 1}",
                        price = Random.nextInt(0, 100)
                    )

                    // Обновляем корзину, создавая новый экземпляр Cart с обновлённым списком
                    cart = cart.copy(products = products + newProduct)

                    val newSum = oldSum + newProduct.price

                    // Показываем Toast ТОЛЬКО при пересечении порога 500
                    if (oldSum <= 500 && newSum > 500) {
                        Toast.makeText(context, "Доставка бесплатная!", Toast.LENGTH_SHORT).show()
                    }
                }
            )

            RemoveProductSection(
                onRemove = {
                    if (products.isNotEmpty()) {
                        // Удаляем последний элемент и обновляем корзину
                        cart = cart.copy(products = products.dropLast(1))
                    }
                },
                isVisible = productSize > 0
            )
        }
    }

    @Composable
    fun AddProductSection(onAdd: () -> Unit) {
        Button(onClick = onAdd) {
            Text(text = "Добавить товар")
        }
    }

    @Composable
    fun RemoveProductSection(onRemove: () -> Unit, isVisible: Boolean) {
        if (isVisible) {
            Button(onClick = onRemove) {
                Text(text = "Удалить товар")
            }
        }
    }
}