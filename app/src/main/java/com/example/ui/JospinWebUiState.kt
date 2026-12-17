package com.example.ui

const val JOSPIN_WEB_URL = "https://jospin-digitale-ai.ai.studio"

sealed interface WebLoadState {
    data object InitialLoading : WebLoadState
    data object Ready : WebLoadState
    data class Error(
        val isOffline: Boolean,
        val errorMessage: String? = null,
    ) : WebLoadState
}

data class JospinWebUiState(
    val targetUrl: String = JOSPIN_WEB_URL,
    val loadState: WebLoadState = WebLoadState.InitialLoading,
    val progress: Int = 0,
    val canGoBack: Boolean = false,
    val isInitialLoadComplete: Boolean = false,
    val reloadTrigger: Int = 0,
)
