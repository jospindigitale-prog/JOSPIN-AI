package com.example.ui

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class JospinWebViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(JospinWebUiState())
    val uiState: StateFlow<JospinWebUiState> = _uiState.asStateFlow()

    private var hasMainFrameErrorInCurrentLoad = false

    fun onPageStarted() {
        hasMainFrameErrorInCurrentLoad = false
        _uiState.update { state ->
            state.copy(
                loadState = if (state.isInitialLoadComplete) {
                    WebLoadState.Ready
                } else {
                    WebLoadState.InitialLoading
                },
                progress = 5,
            )
        }
    }

    fun onProgressChanged(newProgress: Int) {
        val clamped = newProgress.coerceIn(0, 100)
        _uiState.update { state ->
            val shouldMarkReady = clamped >= 80 &&
                !hasMainFrameErrorInCurrentLoad &&
                state.loadState !is WebLoadState.Error
            state.copy(
                progress = clamped,
                isInitialLoadComplete = state.isInitialLoadComplete || shouldMarkReady,
                loadState = if (shouldMarkReady) WebLoadState.Ready else state.loadState,
            )
        }
    }

    fun onPageCommitVisible() {
        if (!hasMainFrameErrorInCurrentLoad) {
            _uiState.update { state ->
                state.copy(
                    isInitialLoadComplete = true,
                    loadState = WebLoadState.Ready,
                )
            }
        }
    }

    fun onPageFinished() {
        _uiState.update { state ->
            if (hasMainFrameErrorInCurrentLoad) {
                state.copy(progress = 100)
            } else {
                state.copy(
                    progress = 100,
                    isInitialLoadComplete = true,
                    loadState = WebLoadState.Ready,
                )
            }
        }
    }

    fun onMainFrameError(context: Context, description: String?) {
        hasMainFrameErrorInCurrentLoad = true
        val offline = !isNetworkAvailable(context)
        _uiState.update { state ->
            state.copy(
                loadState = WebLoadState.Error(
                    isOffline = offline,
                    errorMessage = description,
                ),
            )
        }
    }

    fun onCanGoBackChanged(canGoBack: Boolean) {
        _uiState.update { it.copy(canGoBack = canGoBack) }
    }

    fun retry(context: Context) {
        if (!isNetworkAvailable(context)) {
            _uiState.update {
                it.copy(
                    loadState = WebLoadState.Error(isOffline = true),
                )
            }
            return
        }
        hasMainFrameErrorInCurrentLoad = false
        _uiState.update { state ->
            state.copy(
                loadState = if (state.isInitialLoadComplete) {
                    WebLoadState.Ready
                } else {
                    WebLoadState.InitialLoading
                },
                progress = 5,
                reloadTrigger = state.reloadTrigger + 1,
            )
        }
    }

    companion object {
        fun isNetworkAvailable(context: Context): Boolean {
            val connectivityManager =
                context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                    ?: return true
            val activeNetwork = connectivityManager.activeNetwork ?: return false
            val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
            return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }
    }
}
