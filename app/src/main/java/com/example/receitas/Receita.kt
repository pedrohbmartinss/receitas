package com.example.receitas

import kotlinx.serialization.Serializable

@Serializable
data class Receita(
    val id: Int,
    val nome: String,
    val categoria: String,
    val tempoPreparoMinutos: Int,
    val ingredientes: List<String>,
    val modoPreparo: String,
    val observacao: String? = null,
    val porcoes: Int? = null
)
