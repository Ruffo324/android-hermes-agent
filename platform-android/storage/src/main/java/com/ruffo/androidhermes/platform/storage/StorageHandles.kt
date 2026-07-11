package com.ruffo.androidhermes.platform.storage

/** Capability-oriented reference to Android SAF content. Avoid raw filesystem paths. */
data class SafUriHandle(
    val uri: String,
    val displayName: String? = null,
    val mimeType: String? = null,
    val persistablePermission: PersistablePermission = PersistablePermission.ReadOnly
) {
    init {
        require(uri.startsWith("content://")) { "SAF handles must use content:// URIs" }
    }
}

enum class PersistablePermission { ReadOnly, ReadWrite }

data class DocumentMetadata(
    val handle: SafUriHandle,
    val sizeBytes: Long? = null,
    val lastModifiedEpochMillis: Long? = null
)

data class DocumentBytes(
    val metadata: DocumentMetadata,
    val bytes: ByteArray
) {
    override fun equals(other: Any?): Boolean =
        other is DocumentBytes && metadata == other.metadata && bytes.contentEquals(other.bytes)

    override fun hashCode(): Int = 31 * metadata.hashCode() + bytes.contentHashCode()
}

interface DocumentReader {
    fun metadata(handle: SafUriHandle): DocumentMetadata
    fun readBytes(handle: SafUriHandle): DocumentBytes
}

class FakeDocumentReader(
    documents: Map<SafUriHandle, ByteArray> = emptyMap()
) : DocumentReader {
    private val documents: MutableMap<SafUriHandle, ByteArray> = documents.toMutableMap()

    fun put(handle: SafUriHandle, bytes: ByteArray) {
        documents[handle] = bytes
    }

    override fun metadata(handle: SafUriHandle): DocumentMetadata {
        val bytes = documents[handle] ?: error("No fake document registered for ${handle.uri}")
        return DocumentMetadata(handle = handle, sizeBytes = bytes.size.toLong())
    }

    override fun readBytes(handle: SafUriHandle): DocumentBytes = DocumentBytes(metadata(handle), documents.getValue(handle))
}

fun mapSafUriToHandle(
    uri: String,
    displayName: String? = null,
    mimeType: String? = null,
    writable: Boolean = false
): SafUriHandle = SafUriHandle(
    uri = uri,
    displayName = displayName,
    mimeType = mimeType,
    persistablePermission = if (writable) PersistablePermission.ReadWrite else PersistablePermission.ReadOnly
)
