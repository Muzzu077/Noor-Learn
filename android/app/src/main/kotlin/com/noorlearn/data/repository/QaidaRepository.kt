package com.noorlearn.data.repository

import android.content.Context
import com.noorlearn.domain.model.QaidaBook
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

private val qaidaJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
}

/**
 * Pure JSON decoder for Noorani Qaida asset data (also directly exercised by JVM unit tests).
 */
internal fun parseQaidaBook(rawJson: String): QaidaBook =
    qaidaJson.decodeFromString(QaidaBook.serializer(), rawJson)

/**
 * Loads and caches the complete 17-chapter Noorani Qaida book from bundled assets.
 */
@Singleton
class QaidaRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    @Volatile
    private var cachedBook: QaidaBook? = null

    suspend fun getBook(): QaidaBook = withContext(Dispatchers.IO) {
        cachedBook?.let { return@withContext it }
        val raw = context.assets.open("noorani_qaida.json").bufferedReader().use { it.readText() }
        parseQaidaBook(raw).also { cachedBook = it }
    }
}
