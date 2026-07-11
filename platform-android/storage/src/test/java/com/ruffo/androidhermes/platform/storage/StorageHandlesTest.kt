package com.ruffo.androidhermes.platform.storage

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class StorageHandlesTest {
    @Test
    fun mapsSafUriToReadWriteHandle() {
        val handle = mapSafUriToHandle(
            uri = "content://com.android.providers.documents/tree/primary%3ADocuments",
            displayName = "Documents",
            mimeType = "vnd.android.document/directory",
            writable = true
        )

        assertEquals("Documents", handle.displayName)
        assertEquals(PersistablePermission.ReadWrite, handle.persistablePermission)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsRawFilesystemPaths() {
        mapSafUriToHandle("/sdcard/Download/secrets.txt")
    }

    @Test
    fun fakeReaderReturnsMetadataAndBytes() {
        val handle = mapSafUriToHandle("content://authority/document/1", displayName = "note.txt")
        val reader = FakeDocumentReader(mapOf(handle to "hello".toByteArray()))

        val document = reader.readBytes(handle)

        assertEquals(5L, document.metadata.sizeBytes)
        assertArrayEquals("hello".toByteArray(), document.bytes)
    }
}
