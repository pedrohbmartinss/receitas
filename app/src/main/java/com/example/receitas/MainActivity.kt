package com.example.receitas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MaterialTheme {
                AppReceitas()
            }
        }
    }
}

@Composable
fun AppReceitas(viewModel: ReceitasViewModel = viewModel()) {
    val pilha = rememberNavBackStack(RotaLista)

    NavDisplay(
        backStack = pilha,
        onBack = { pilha.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<RotaLista> {
                TelaLista(
                    viewModel = viewModel,
                    aoEscolherReceita = { id -> pilha.add(RotaDetalhe(id)) },
                    aoAbrirFavoritos = { pilha.add(RotaFavoritos) }
                )
            }
            entry<RotaDetalhe> { rota ->
                TelaDetalhe(
                    idReceita = rota.idReceita,
                    viewModel = viewModel,
                    aoVoltar = { pilha.removeLastOrNull() }
                )
            }
            entry<RotaFavoritos> {
                TelaFavoritos(
                    viewModel = viewModel,
                    aoEscolherReceita = { id -> pilha.add(RotaDetalhe(id)) },
                    aoVoltar = { pilha.removeLastOrNull() }
                )
            }
        }
    )
}
