package com.example.tugasku_adhammaula_0102524001.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tugasku_adhammaula_0102524001.data.dto.PostDto
import com.example.tugasku_adhammaula_0102524001.data.repository.PostRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface PostUiState {
    data object Loading : PostUiState
    data class Success(
        val posts: List<PostDto>,
        val query: String,
        val isRefreshing: Boolean = false
    ) : PostUiState
    data class Empty(val query: String) : PostUiState
    data class Error(val message: String) : PostUiState
}

sealed interface PostDetailUiState {
    data object Loading : PostDetailUiState
    data class Success(val post: PostDto) : PostDetailUiState
    data class Error(val message: String) : PostDetailUiState
}

@OptIn(FlowPreview::class)
class PostViewModel(
    private val repository: PostRepository = PostRepository()
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)

    private val _detailUiState = MutableStateFlow<PostDetailUiState>(PostDetailUiState.Loading)
    val detailUiState: StateFlow<PostDetailUiState> = _detailUiState.asStateFlow()

    /**
     * Reactive Data Pipeline Challenge (Pertemuan 9):
     * Combining search query stream + repository data stream + refresh state + error state.
     * Flow operators used:
     * 1. debounce(300L) - delay input user search
     * 2. distinctUntilChanged() - prevent duplicate query emissions
     * 3. combine() - merge multiple data streams reactively
     * 4. catch() - handle flow stream errors without swallowing CancellationException
     * 5. stateIn() - export read-only StateFlow to UI
     */
    val uiState: StateFlow<PostUiState> = combine(
        _searchQuery.debounce(300L).distinctUntilChanged(),
        repository.postsFlow,
        _isRefreshing,
        _errorMessage
    ) { query, posts, refreshing, error ->
        when {
            error != null -> {
                PostUiState.Error(error)
            }
            posts.isEmpty() && !refreshing -> {
                PostUiState.Loading
            }
            else -> {
                val filteredPosts = if (query.isBlank()) {
                    posts
                } else {
                    posts.filter { post ->
                        post.title.contains(query, ignoreCase = true) ||
                                post.body.contains(query, ignoreCase = true)
                    }
                }
                if (filteredPosts.isEmpty() && posts.isNotEmpty()) {
                    PostUiState.Empty(query = query)
                } else if (posts.isEmpty()) {
                    PostUiState.Loading
                } else {
                    PostUiState.Success(
                        posts = filteredPosts,
                        query = query,
                        isRefreshing = refreshing
                    )
                }
            }
        }
    }.catch { e ->
        if (e is CancellationException) throw e
        emit(PostUiState.Error(e.localizedMessage ?: "Terjadi kesalahan pada pipeline data."))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = PostUiState.Loading
    )

    init {
        refreshPosts()
    }

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun refreshPosts() {
        viewModelScope.launch {
            _isRefreshing.value = true
            _errorMessage.value = null
            try {
                repository.refreshPosts()
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                _errorMessage.value =
                    "Tidak ada koneksi internet. Periksa jaringan Anda lalu coba lagi."
            } catch (e: HttpException) {
                _errorMessage.value =
                    "Gagal mengambil data dari server (Kode HTTP ${e.code()})."
            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage ?: "Terjadi kesalahan tidak terduga."
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun loadPostDetail(postId: Int) {
        viewModelScope.launch {
            _detailUiState.value = PostDetailUiState.Loading
            try {
                val post = repository.getPostById(postId)
                _detailUiState.value = PostDetailUiState.Success(post)
            } catch (e: CancellationException) {
                throw e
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