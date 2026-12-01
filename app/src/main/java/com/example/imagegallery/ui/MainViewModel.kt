package com.example.imagegallery.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.imagegallery.data.DogImage
import com.example.imagegallery.data.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val allImages = mutableListOf<DogImage>()
    private var isLoading = false

    init {
        loadImages(isInitial = true)
    }

    fun loadImages(isInitial: Boolean = false) {
        if (isLoading) return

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
                val response = RetrofitClient.api.getImages(20)
                val newImages = response.message.mapIndexed { index, url ->
                    DogImage(
                        id = "${allImages.size + index}",
                        url = url
                    )
                }

                allImages.addAll(newImages)

                _uiState.value = UiState.Success(
                    images = allImages.toList(),
                    isLoadingMore = false
                )
            } catch (e: Exception) {
                val errorMessage = e.message ?: e.javaClass.simpleName
                if (isInitial || allImages.isEmpty()) {
                    _uiState.value = UiState.Error(errorMessage)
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
        allImages.clear()
        loadImages(isInitial = true)
    }
}