package com.windroid.feature.files

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.windroid.core.root.RootRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FileExplorerState(
    val currentPath: String = "",
    val items: List<FileItem> = emptyList(),
    val selectedItem: FileItem? = null,
    val previewText: String? = null,
    val searchQuery: String = "",
    val rootMode: Boolean = false,
    val isGridMode: Boolean = false,
    val showPreviewPane: Boolean = true,
    val error: String? = null,
)

@HiltViewModel
class FileExplorerViewModel @Inject constructor(
    val repository: FileRepository,
    rootRepository: RootRepository,
) : ViewModel() {
    val isRooted: StateFlow<Boolean> = rootRepository.isRooted

    private val _state = MutableStateFlow(FileExplorerState(currentPath = repository.internalStoragePath))
    val state: StateFlow<FileExplorerState> = _state.asStateFlow()

    init {
        navigateTo(repository.internalStoragePath)
    }

    fun navigateTo(path: String) {
        viewModelScope.launch {
            val res = repository.listDirectory(path, _state.value.rootMode)
            _state.update {
                it.copy(
                    currentPath = path,
                    items = res.getOrDefault(emptyList()),
                    selectedItem = null,
                    previewText = null,
                    error = res.exceptionOrNull()?.message,
                )
            }
        }
    }

    fun navigateUp() {
        val current = _state.value.currentPath.trimEnd('/')
        if (current.isEmpty() || current == "/") return
        val parent = current.substringBeforeLast('/').ifEmpty { "/" }
        navigateTo(parent)
    }

    fun toggleRootMode(enabled: Boolean) {
        _state.update { it.copy(rootMode = enabled) }
        navigateTo(_state.value.currentPath)
    }

    fun toggleGridMode() {
        _state.update { it.copy(isGridMode = !it.isGridMode) }
    }

    fun updateSearch(query: String) {
        _state.update { it.copy(searchQuery = query) }
    }

    fun selectItem(item: FileItem) {
        _state.update { it.copy(selectedItem = item, previewText = null) }
        if (!item.isDirectory && isTextFile(item.name)) {
            viewModelScope.launch {
                val res = repository.readTextPreview(item, _state.value.rootMode)
                _state.update { it.copy(previewText = res.getOrNull()) }
            }
        }
    }

    fun openItem(item: FileItem) {
        if (item.isDirectory) {
            navigateTo(item.path)
        } else {
            repository.openWithSystem(item)
        }
    }

    fun createFolder(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val res = repository.createFolder(_state.value.currentPath, name.trim(), _state.value.rootMode)
            if (res.isSuccess) navigateTo(_state.value.currentPath)
            else _state.update { it.copy(error = res.exceptionOrNull()?.message) }
        }
    }

    fun deleteSelected(confirmed: Boolean) {
        val target = _state.value.selectedItem ?: return
        viewModelScope.launch {
            val res = repository.deleteItem(target, _state.value.rootMode, confirmed)
            if (res.isSuccess) navigateTo(_state.value.currentPath)
            else _state.update { it.copy(error = res.exceptionOrNull()?.message) }
        }
    }

    private fun isTextFile(name: String): Boolean {
        val ext = name.substringAfterLast('.', "").lowercase()
        return ext in setOf("txt", "md", "json", "xml", "log", "conf", "prop", "sh", "kt", "kts", "gradle")
    }
}
