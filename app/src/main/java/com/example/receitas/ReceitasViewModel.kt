package com.example.receitas

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import java.io.IOException

class ReceitasViewModel(application: Application) : AndroidViewModel(application) {
    private val repositorio = RepositorioReceitas(application)

    private val _receitas = MutableStateFlow<EstadoTela<List<Receita>>>(EstadoTela.Carregando)
    val receitas: StateFlow<EstadoTela<List<Receita>>> = _receitas.asStateFlow()

    private val _favoritos = MutableStateFlow<Set<Int>>(emptySet())
    val favoritos: StateFlow<Set<Int>> = _favoritos.asStateFlow()

    init {
        carregarReceitas()
    }

    fun carregarReceitas() {
        viewModelScope.launch {
            _receitas.value = EstadoTela.Carregando
            try {
                _favoritos.value = repositorio.carregarFavoritos()
                val lista = repositorio.buscarReceitas()
                _receitas.value = if (lista.isEmpty()) EstadoTela.Vazio else EstadoTela.Sucesso(lista)
            } catch (erro: IOException) {
                _receitas.value = EstadoTela.Erro("Não foi possível ler o arquivo de receitas.")
            } catch (erro: SerializationException) {
                _receitas.value = EstadoTela.Erro("O arquivo de receitas está em um formato inválido.")
            }
        }
    }

    fun alternarFavorito(id: Int) {
        val atuais = _favoritos.value
        val novos = if (id in atuais) atuais - id else atuais + id
        _favoritos.value = novos

        viewModelScope.launch {
            try {
                repositorio.salvarFavoritos(novos)
            } catch (erro: IOException) {
            }
        }
    }
}
