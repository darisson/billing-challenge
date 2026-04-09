package com.darisson.billingchallenge.presentation.navigation

import ProductScreen
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.darisson.billingchallenge.presentation.product.ProductViewModel

@Composable
fun AppNavGraph(viewModel: ProductViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "product"
    ) {
        composable("product") {
            ProductScreen(viewModel = viewModel)
        }
    }
}