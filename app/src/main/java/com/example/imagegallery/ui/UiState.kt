package com.example.imagegallery.ui

import com.example.imagegallery.data.PicsumImage

sealed class UiState {
    object Loading : UiState()
    data class Success(
        val images: List<PicsumImage>,
        val isLoadingMore: Boolean = false
    ) : UiState()
    data class Error(val message: String) : UiState()
}
