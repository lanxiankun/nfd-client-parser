package cn.qaiu.nfd.android

import cn.qaiu.nfd.android.termux.StoragePaths
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class StoragePathsTest {

    private val ext = "com.android.externalstorage.documents"
    private val root = "/storage/emulated/0"

    @Test
    fun mapsPickedFoldersToRealPaths() {
        assertEquals("/storage/emulated/0/Download/nfd", StoragePaths.fromTreeDocument(ext, "primary:Download/nfd", root))
        assertEquals("/storage/emulated/0", StoragePaths.fromTreeDocument(ext, "primary:", root))
        assertEquals("/storage/emulated/0/Documents", StoragePaths.fromTreeDocument(ext, "home:", root))
        assertEquals("/storage/1A2B-3C4D/Movies", StoragePaths.fromTreeDocument(ext, "1A2B-3C4D:Movies", root))
        assertEquals(
            "/storage/emulated/0/Download/x",
            StoragePaths.fromTreeDocument("com.android.providers.downloads.documents", "raw:/storage/emulated/0/Download/x", root),
        )
        assertNull(StoragePaths.fromTreeDocument("com.android.providers.downloads.documents", "msd:12", root))
        assertNull(StoragePaths.fromTreeDocument("com.google.android.apps.docs.storage", "abc", root))
        assertNull(StoragePaths.fromTreeDocument(null, "primary:x", root))
    }

    @Test
    fun uniqueDisplayNameAvoidsCollisions() {
        assertEquals("a.zip", StoragePaths.uniqueDisplayName(emptySet(), "a.zip"))
        assertEquals("a (1).zip", StoragePaths.uniqueDisplayName(setOf("a.zip"), "a.zip"))
        assertEquals("a (2).zip", StoragePaths.uniqueDisplayName(setOf("a.zip", "a (1).zip"), "a.zip"))
        assertEquals("notes (1)", StoragePaths.uniqueDisplayName(setOf("notes"), "notes"))
        assertEquals("file", StoragePaths.uniqueDisplayName(emptySet(), ""))
        assertEquals("file (1)", StoragePaths.uniqueDisplayName(setOf("file"), ""))
    }
}
