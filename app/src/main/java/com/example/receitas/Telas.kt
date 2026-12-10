package com.example.receitas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaLista(
    viewModel: ReceitasViewModel,
    aoEscolherReceita: (Int) -> Unit,
    aoAbrirFavoritos: () -> Unit
) {
    val estado by viewModel.receitas.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.titulo_lista)) },
                actions = {
                    TextButton(onClick = aoAbrirFavoritos) {
                        Text(stringResource(R.string.botao_favoritos))
                    }
                }
            )
        }
    ) { espacamento ->
        Box(modifier = Modifier.padding(espacamento).fillMaxSize()) {
            when (val atual = estado) {
                is EstadoTela.Carregando -> MensagemCarregando()
                is EstadoTela.Erro -> MensagemErro(atual.mensagem) { viewModel.carregarReceitas() }
                is EstadoTela.Vazio -> MensagemVazia(stringResource(R.string.nenhuma_receita))
                is EstadoTela.Sucesso -> ListaDeReceitas(atual.dados, aoEscolherReceita)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaDetalhe(
    idReceita: Int,
    viewModel: ReceitasViewModel,
    aoVoltar: () -> Unit
) {
    val estado by viewModel.receitas.collectAsState()
    val favoritos by viewModel.favoritos.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.titulo_detalhe)) },
                navigationIcon = {
                    TextButton(onClick = aoVoltar) { Text(stringResource(R.string.botao_voltar)) }
                }
            )
        }
    ) { espacamento ->
        Box(modifier = Modifier.padding(espacamento).fillMaxSize()) {
            when (val atual = estado) {
                is EstadoTela.Carregando -> MensagemCarregando()
                is EstadoTela.Erro -> MensagemErro(atual.mensagem) { viewModel.carregarReceitas() }
                is EstadoTela.Vazio -> MensagemVazia(stringResource(R.string.receita_nao_encontrada))
                is EstadoTela.Sucesso -> {
                    val receita = atual.dados.find { item -> item.id == idReceita }
                    if (receita == null) {
                        MensagemVazia(stringResource(R.string.receita_nao_encontrada))
                    } else {
                        ConteudoDetalhe(
                            receita = receita,
                            estaFavorita = receita.id in favoritos,
                            aoFavoritar = { viewModel.alternarFavorito(receita.id) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaFavoritos(
    viewModel: ReceitasViewModel,
    aoEscolherReceita: (Int) -> Unit,
    aoVoltar: () -> Unit
) {
    val estado by viewModel.receitas.collectAsState()
    val favoritos by viewModel.favoritos.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.titulo_favoritos)) },
                navigationIcon = {
                    TextButton(onClick = aoVoltar) { Text(stringResource(R.string.botao_voltar)) }
                }
            )
        }
    ) { espacamento ->
        Box(modifier = Modifier.padding(espacamento).fillMaxSize()) {
            when (val atual = estado) {
                is EstadoTela.Carregando -> MensagemCarregando()
                is EstadoTela.Erro -> MensagemErro(atual.mensagem) { viewModel.carregarReceitas() }
                is EstadoTela.Vazio -> MensagemVazia(stringResource(R.string.nenhuma_receita))
                is EstadoTela.Sucesso -> {
                    val favoritas = atual.dados.filter { receita -> receita.id in favoritos }
                    if (favoritas.isEmpty()) {
                        MensagemVazia(stringResource(R.string.nenhum_favorito))
                    } else {
                        ListaDeReceitas(favoritas, aoEscolherReceita)
                    }
                }
            }
        }
    }
}

@Composable
private fun ListaDeReceitas(receitas: List<Receita>, aoEscolherReceita: (Int) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(receitas, key = { receita -> receita.id }) { receita ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { aoEscolherReceita(receita.id) }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(receita.nome, style = MaterialTheme.typography.titleMedium)
                    Text(receita.categoria)
                    Text(stringResource(R.string.tempo_preparo, receita.tempoPreparoMinutos))
                }
            }
        }
    }
}

@Composable
private fun ConteudoDetalhe(
    receita: Receita,
    estaFavorita: Boolean,
    aoFavoritar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(receita.nome, style = MaterialTheme.typography.headlineSmall)
        Text(receita.categoria)
        Text(stringResource(R.string.tempo_preparo, receita.tempoPreparoMinutos))

        val porcoes = receita.porcoes
        if (porcoes != null) {
            Text(stringResource(R.string.rendimento, porcoes))
        }

        Text(stringResource(R.string.titulo_ingredientes), style = MaterialTheme.typography.titleMedium)
        Text(receita.ingredientes.joinToString("\n") { ingrediente -> "• $ingrediente" })

        Text(stringResource(R.string.titulo_modo_preparo), style = MaterialTheme.typography.titleMedium)
        Text(receita.modoPreparo)

        val observacao = receita.observacao
        if (observacao != null) {
            Text(stringResource(R.string.titulo_observacao), style = MaterialTheme.typography.titleMedium)
            Text(observacao)
        }

        if (estaFavorita) {
            Text(stringResource(R.string.status_favorita))
        } else {
            Text(stringResource(R.string.status_nao_favorita))
        }
        Button(onClick = aoFavoritar, modifier = Modifier.fillMaxWidth()) {
            if (estaFavorita) {
                Text(stringResource(R.string.botao_desfavoritar))
            } else {
                Text(stringResource(R.string.botao_favoritar))
            }
        }
    }
}

@Composable
private fun MensagemCarregando() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Text(
            text = stringResource(R.string.carregando),
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}

@Composable
private fun MensagemErro(mensagem: String, aoTentarNovamente: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = mensagem, textAlign = TextAlign.Center)
        Button(onClick = aoTentarNovamente, modifier = Modifier.padding(top = 16.dp)) {
            Text(stringResource(R.string.botao_tentar_novamente))
        }
    }
}

@Composable
private fun MensagemVazia(mensagem: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = mensagem, textAlign = TextAlign.Center)
    }
}
