package com.example.tugasku_adhammaula_0102524001.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tugasku_adhammaula_0102524001.data.dto.PostDto
import com.example.tugasku_adhammaula_0102524001.data.repository.PostRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface PostUiState {
    data object Loading : PostUiState
    data class Success(val posts: List<PostDto>) : PostUiState
    data object Empty : PostUiState
    data class Error(val message: String) : PostUiState
}

sealed interface PostDetailUiState {
    data object Loading : PostDetailUiState
    data class Success(val post: PostDto) : PostDetailUiState
    data class Error(val message: String) : PostDetailUiState
}

class PostViewModel(
    private val repository: PostRepository = PostRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<PostUiState>(PostUiState.Loading)
    val uiState: StateFlow<PostUiState> = _uiState.asStateFlow()

    private val _detailUiState = MutableStateFlow<PostDetailUiState>(PostDetailUiState.Loading)
    val detailUiState: StateFlow<PostDetailUiState> = _detailUiState.asStateFlow()

    init {
        loadPosts()
    }

    fun loadPosts() {
        viewModelScope.launch {
            _uiState.value = PostUiState.Loading
            try {
                val result = repository.getPosts()
                _uiState.value = if (result.isEmpty()) {
                    PostUiState.Empty
                } else {
                    PostUiState.Success(result)
                }
            } catch (e: IOException) {
                _uiState.value = PostUiState.Error(
                    "Tidak ada koneksi internet. Periksa jaringan Anda lalu coba lagi."
                )
            } catch (e: HttpException) {
                _uiState.value = PostUiState.Error(
                    "Gagal mengambil data dari server (Kode HTTP ${e.code()})."
                )
            } catch (e: Exception) {
                _uiState.value = PostUiState.Error(
                    e.localizedMessage ?: "Terjadi kesalahan tidak terduga."
                )
            }
        }
    }

    fun loadPostDetail(postId: Int) {
        viewModelScope.launch {
            _detailUiState.value = PostDetailUiState.Loading
            try {
                val post = repository.getPostById(postId)
                _detailUiState.value = PostDetailUiState.Success(post)
            } catch (e: IOException) {
                _detailUiState.value = PostDetailUiState.Error(
                    "Tidak ada koneksi internet saat memuat detail artikel."
                )
            } catch (e: HttpException) {
                _detailUiState.value = PostDetailUiState.Error(
                    "Artikel tidak ditemukan atau endpoint salah (HTTP ${e.code()})."
                )
            } catch (e: Exception) {
                _detailUiState.value = PostDetailUiState.Error(
                    e.localizedMessage ?: "Gagal memuat detail artikel."
                )
            }
        }
    }
}