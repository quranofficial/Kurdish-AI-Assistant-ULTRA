package com.quranofficial.kurdishassistant

import android.content.Context
import android.net.Uri

object DocumentReader {
    fun readText(context: Context, uri: Uri, maxChars: Int = 10_000): String {
        val stream = context.contentResolver.openInputStream(uri)
            ?: throw IllegalStateException("نەتوانرا فایلەکە بکرێتەوە.")
        stream.bufferedReader(Charsets.UTF_8).use { reader ->
            val result = StringBuilder()
            val buffer = CharArray(2048)
            while (result.length < maxChars) {
                val count = reader.read(buffer, 0, minOf(buffer.size, maxChars - result.length))
                if (count < 0) break
                result.append(buffer, 0, count)
            }
            if (result.isEmpty()) throw IllegalStateException("ناوەڕۆکی فایلەکە بەتاڵە یان ناتوانرێت بخوێندرێتەوە.")
            return result.toString()
        }
    }
}
