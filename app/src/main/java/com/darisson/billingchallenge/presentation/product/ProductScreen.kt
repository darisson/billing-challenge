import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.darisson.billingchallenge.domain.model.PurchaseStatus
import com.darisson.billingchallenge.presentation.product.ProductViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.ui.graphics.Color

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductScreen(
    viewModel: ProductViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? Activity
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.purchaseStatus) {
        val message = when (val status = state.purchaseStatus) {
            PurchaseStatus.Idle -> null
            PurchaseStatus.Loading -> "Processando compra..."
            is PurchaseStatus.Success -> "Compra realizada com sucesso"
            is PurchaseStatus.Cancelled -> status.message
            is PurchaseStatus.Error -> "Erro: ${status.message}"
        }

        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearPurchaseStatusMessage()
        }
    }

    val snackbarContainerColor = when (state.purchaseStatus) {
        is PurchaseStatus.Success -> Color(0xFF2E7D32)
        is PurchaseStatus.Error -> Color(0xFFC62828)
        is PurchaseStatus.Cancelled -> Color(0xFFEF6C00)
        PurchaseStatus.Loading -> MaterialTheme.colorScheme.inverseSurface
        PurchaseStatus.Idle -> MaterialTheme.colorScheme.inverseSurface
    }

    val snackbarContentColor = when (state.purchaseStatus) {
        is PurchaseStatus.Success,
        is PurchaseStatus.Error,
        is PurchaseStatus.Cancelled -> Color.White

        PurchaseStatus.Loading,
        PurchaseStatus.Idle -> MaterialTheme.colorScheme.inverseOnSurface
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Billing Challenge") })
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { snackbarData: SnackbarData ->
                Snackbar(
                    snackbarData = snackbarData,
                    containerColor = snackbarContainerColor,
                    contentColor = snackbarContentColor
                )
            }
        }

    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            when {
                state.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.padding(24.dp))
                }

                state.errorMessage != null -> {
                    Text(
                        text = state.errorMessage ?: "Erro",
                        modifier = Modifier.padding(24.dp)
                    )
                }

                else -> {
                    val product = state.product
                    if (product != null) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            item {
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            product.name,
                                            style = MaterialTheme.typography.headlineSmall
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(product.description)
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = "Preço: ${product.price}",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Button(
                                            onClick = {
                                                if (activity != null) {
                                                    viewModel.onBuyClicked(activity)
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Comprar")
                                        }
                                    }
                                }
                            }

                            item {
                                Text(
                                    text = "Histórico de compras",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }

                            items(
                                items = state.history,
                                key = { it.id }
                            ) { item ->
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text("Produto: ${item.productName}")
                                        Text("OrderId: ${item.orderId ?: "-"}")
                                        Text(
                                            "Data: ${
                                                SimpleDateFormat(
                                                    "dd/MM/yyyy HH:mm",
                                                    Locale.getDefault()
                                                ).format(Date(item.purchasedAt))
                                            }"
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Button(
                                            onClick = {
                                                viewModel.onCancelPurchaseClicked(item.id)
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Cancelar compra")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}