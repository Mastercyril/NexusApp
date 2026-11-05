package com.example.evolution

internal const val RAG_CHUNK_SIZE = 800
internal const val RAG_CHUNK_OVERLAP = 100

data class IngestedPiece(
    val topic: String,
    val content: String,
    val typeTag: String
)

data class IngestResult(
    val artifact: IngestedArtifact,
    val pieces: List<IngestedPiece>
)

/**
 * Splits ingested text into pieces of about [size] characters, repeating about
 * [overlap] characters so a phrase that lands on a boundary stays searchable.
 */
internal fun chunkText(
    text: String,
    size: Int = RAG_CHUNK_SIZE,
    overlap: Int = RAG_CHUNK_OVERLAP
): List<String> {
    if (text.isEmpty()) return emptyList()
    val window = size.coerceAtLeast(1)
    val step = (window - overlap).coerceAtLeast(1)
    if (text.length <= window) return listOf(text)
    val chunks = ArrayList<String>()
    var start = 0
    while (start < text.length) {
        val end = (start + window).coerceAtMost(text.length)
        val piece = text.substring(start, end)
        if (piece.isNotEmpty()) chunks.add(piece)
        if (end >= text.length) break
        val next = start + step
        if (next <= start) break
        start = next
    }
    return chunks
}

internal fun ragTypeTag(type: ArtifactType, pasted: Boolean): String = when {
    type == ArtifactType.ZIP_ARCHIVE -> "zip"
    type == ArtifactType.RAG_DATASET -> "rag"
    pasted -> "text"
    else -> "file"
}

private val TEXT_EXTENSIONS = setOf(
    "txt", "md", "markdown", "py", "qasm", "json", "csv", "xml", "html", "htm",
    "yml", "yaml", "kt", "kts", "java", "js", "ts", "tsx", "c", "cpp", "h", "hpp",
    "rs", "go", "sql", "toml", "ini", "cfg", "log", "tex", "rst", "css", "sh",
    "properties", "gradle"
)

private val BINARY_EXTENSIONS = setOf(
    "png", "jpg", "jpeg", "gif", "webp", "bmp", "ico", "pdf", "zip", "gz", "7z",
    "rar", "exe", "dll", "so", "dylib", "class", "jar", "apk", "bin", "dat",
    "mp3", "mp4", "wav", "ogg", "woff", "woff2", "ttf", "otf", "pyc", "o", "a",
    "heic", "mov", "avi", "wasm"
)

internal fun isTextPayload(name: String, bytes: ByteArray): Boolean {
    if (bytes.isEmpty()) return false
    val ext = name.substringAfterLast('.', missingDelimiterValue = "")
        .substringBefore('?')
        .lowercase()
    if (ext in BINARY_EXTENSIONS) return false
    if (bytes.any { it == 0.toByte() }) return false
    if (ext.isEmpty() || ext in TEXT_EXTENSIONS) return true
    val printable = bytes.count { b ->
        val c = b.toInt() and 0xFF
        c == 9 || c == 10 || c == 13 || c in 32..126
    }
    return printable * 10 >= bytes.size * 9
}

internal fun piecesFromPayload(name: String, bytes: ByteArray, typeTag: String): List<IngestedPiece> {
    if (!isTextPayload(name, bytes)) return emptyList()
    val topic = name.substringAfterLast('/').ifBlank { name }
    return chunkText(bytes.toString(Charsets.UTF_8)).map { piece ->
        IngestedPiece(topic = topic, content = piece, typeTag = typeTag)
    }
}

internal fun piecesFromText(topic: String, text: String, typeTag: String): List<IngestedPiece> {
    return chunkText(text).map { piece ->
        IngestedPiece(topic = topic, content = piece, typeTag = typeTag)
    }
}
