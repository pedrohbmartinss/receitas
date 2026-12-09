package com.example.receitas

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException

class RepositorioReceitas(private val contexto: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    private val arquivoFavoritos = File(contexto.filesDir, "favoritos.json")

    private val trava = Mutex()

    suspend fun buscarReceitas(): List<Receita> = withContext(Dispatchers.IO) {
        val texto = contexto.assets.open("receitas.json").bufferedReader().use { leitor ->
            leitor.readText()
        }
        json.decodeFromString<List<Receita>>(texto)
    }

    suspend fun carregarFavoritos(): Set<Int> = withContext(Dispatchers.IO) {
        if (!arquivoFavoritos.exists()) {
            emptySet()
        } else {
            try {
                json.decodeFromString<List<Int>>(arquivoFavoritos.readText()).toSet()
            } catch (erro: IOException) {
                emptySet()
            } catch (erro: SerializationException) {
                emptySet()
            }
        }
    }

    suspend fun salvarFavoritos(ids: Set<Int>) {
        trava.withLock {
            withContext(Dispatchers.IO) {
                arquivoFavoritos.writeText(json.encodeToString(ids.toList()))
            }
        }
    }
}
