package com.windroid.feature.files

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import com.windroid.core.root.usecase.RootFileUseCase
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

data class FileItem(
    val path: String,
    val name: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val lastModified: Long,
    val isRootPath: Boolean = false,
)

@Singleton
class FileRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val rootFileUseCase: RootFileUseCase,
) {
    val internalStoragePath: String get() = Environment.getExternalStorageDirectory().absolutePath

    fun quickAccessPaths(): List<Pair<String, String>> = listOf(
        "Dahili Depolama" to internalStoragePath,
        "Indirilenler" to File(internalStoragePath, "Download").absolutePath,
        "Belgeler" to File(internalStoragePath, "Documents").absolutePath,
        "Resimler" to File(internalStoragePath, "Pictures").absolutePath,
        "Muzik" to File(internalStoragePath, "Music").absolutePath,
        "Videolar" to File(internalStoragePath, "Movies").absolutePath,
    )

    val rootPartitionPaths: List<Pair<String, String>> = listOf(
        "/ (Kok)" to "/",
        "/system" to "/system",
        "/data" to "/data",
        "/vendor" to "/vendor",
        "/cache" to "/cache",
    )

    suspend fun listDirectory(path: String, useRoot: Boolean): Result<List<FileItem>> = withContext(Dispatchers.IO) {
        if (useRoot && isSystemPath(path)) {
            val res = rootFileUseCase.list(path)
            if (res.isFailure) return@withContext Result.failure(res.exceptionOrNull()!!)
            val lines = res.getOrNull()?.output.orEmpty()
            val items = lines
                .drop(1) // "total ..."
                .mapNotNull { line -> parseLsLine(path, line) }
                .filter { it.name != "." && it.name != ".." }
                .sortedWith(compareByDescending<FileItem> { it.isDirectory }.thenBy { it.name.lowercase() })
            return@withContext Result.success(items)
        }
        runCatching {
            val dir = File(path)
            dir.listFiles().orEmpty()
                .map { f ->
                    FileItem(
                        path = f.absolutePath,
                        name = f.name,
                        isDirectory = f.isDirectory,
                        sizeBytes = if (f.isFile) f.length() else 0L,
                        lastModified = f.lastModified(),
                        isRootPath = false,
                    )
                }
                .sortedWith(compareByDescending<FileItem> { it.isDirectory }.thenBy { it.name.lowercase() })
        }
    }

    suspend fun readTextPreview(item: FileItem, useRoot: Boolean): Result<String> = withContext(Dispatchers.IO) {
        if (useRoot && item.isRootPath) {
            return@withContext rootFileUseCase.readText(item.path).map { it.output.joinToString("\n") }
        }
        runCatching { File(item.path).readText().take(8000) }
    }

    suspend fun createFolder(parentPath: String, name: String, useRoot: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        val target = "$parentPath/$name".replace("//", "/")
        if (useRoot && isSystemPath(parentPath)) {
            return@withContext rootFileUseCase.mkdir(target).map {}
        }
        runCatching {
            if (!File(target).mkdirs()) error("Klasor olusturulamadi")
        }
    }

    suspend fun deleteItem(item: FileItem, useRoot: Boolean, confirmed: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        if (useRoot && item.isRootPath) {
            return@withContext rootFileUseCase.delete(item.path, confirmed).map {}
        }
        runCatching {
            val f = File(item.path)
            val ok = if (f.isDirectory) f.deleteRecursively() else f.delete()
            if (!ok) error("Silme islemi basarisiz")
        }
    }

    fun openWithSystem(item: FileItem): Result<Unit> = runCatching {
        val file = File(item.path)
        val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val ext = file.extension.lowercase()
        val mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "*/*"
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, mime)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    private fun isSystemPath(path: String): Boolean {
        return path == "/" || path.startsWith("/system") || path.startsWith("/data") ||
            path.startsWith("/vendor") || path.startsWith("/cache")
    }

    private fun parseLsLine(parent: String, line: String): FileItem? {
        val parts = line.trim().split(Regex("\\s+"))
        if (parts.size < 8) return null
        val perms = parts[0]
        val isDir = perms.startsWith("d")
        val size = parts.getOrNull(4)?.toLongOrNull() ?: 0L
        val name = parts.drop(7).joinToString(" ").substringBefore(" -> ")
        if (name.isBlank()) return null
        return FileItem(
            path = (parent.trimEnd('/') + "/" + name),
            name = name,
            isDirectory = isDir,
            sizeBytes = size,
            lastModified = System.currentTimeMillis(),
            isRootPath = true,
        )
    }
}
