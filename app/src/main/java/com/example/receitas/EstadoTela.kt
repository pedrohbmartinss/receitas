package com.example.receitas

sealed class EstadoTela<out T> {
    object Carregando : EstadoTela<Nothing>()

    data class Erro(val mensagem: String) : EstadoTela<Nothing>()

    object Vazio : EstadoTela<Nothing>()

    data class Sucesso<T>(val dados: T) : EstadoTela<T>()
}
