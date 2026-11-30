package com.example.imagegallery.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.imagegallery.data.PicsumImage
import com.example.imagegallery.data.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val allImages = mutableListOf<PicsumImage>()
    private var currentPage = 1
    private var isLoading = false
    private var endReached = false

    init {
        loadImages(isInitial = true)
    }

    fun loadImages(isInitial: Boolean = false) {
        if (isLoading || endReached) return

        viewModelScope.launch {
            isLoading = true

            if (isInitial) {
                _uiState.value = UiState.Loading
            } else {
                val current = _uiState.value
                if (current is UiState.Success) {
                    _uiState.value = current.copy(isLoadingMore = true)
                }
            }

            try {
                val newImages = RetrofitClient.api.getImages(page = currentPage)

                if (newImages.isEmpty()) {
                    endReached = true
                } else {
                    allImages.addAll(newImages)
                    currentPage++
                }

                _uiState.value = UiState.Success(
                    images = allImages.toList(),
                    isLoadingMore = false
                )
            } catch (e: Exception) {
                if (isInitial || allImages.isEmpty()) {
                    _uiState.value = UiState.Error(e.message ?: "Ошибка загрузки")
                } else {
                    _uiState.value = UiState.Success(
                        images = allImages.toList(),
                        isLoadingMore = false
                    )
                }
            } finally {
                isLoading = false
            }
        }
    }

    fun retry() {
        currentPage = 1
        endReached = false
        allImages.clear()
        loadImages(isInitial = true)
    }
}
