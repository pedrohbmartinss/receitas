package com.example.receitas

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object RotaLista : NavKey

@Serializable
data class RotaDetalhe(val idReceita: Int) : NavKey

@Serializable
data object RotaFavoritos : NavKey
