package com.alfred.desktop.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.alfred.desktop.state.app.AppState
import com.alfred.desktop.state.content.ArtistState
import com.alfred.desktop.ui.layouts.LayoutUtils
import com.alfred.desktop.utils.saveArtistPhoto
import com.alfred.shared.model.ArtistItem
import com.alfred.shared.settings.Settings
import com.alfred.shared.ui.navigation.LocalNavigator
import com.alfred.shared.ui.screens.AboutArtistContent
import com.alfred.shared.ui.screens.ArtistPhotoActions
import com.alfred.shared.viewmodels.AboutArtistViewModel
import com.alfred.shared.viewmodels.artistCatalogTitles
import kotlinx.coroutines.launch

@Composable
fun AboutArtistScreenHost(
    artistId: String,
    artistName: String,
    initialInfo: ArtistItem? = null,
) {
    val navigator = LocalNavigator.current
    val scope = rememberCoroutineScope()
    val viewModel = remember(artistId, artistName) { AboutArtistViewModel(artistId, artistName, scope) }
    val uiState by viewModel.uiState.collectAsState()
    val catalogTitles = remember(ArtistState.artistData) { artistCatalogTitles(ArtistState.artistData) }
    var handledRefreshKey by remember(viewModel) { mutableIntStateOf(LayoutUtils.contentRefreshKey) }
    LaunchedEffect(
        viewModel,
        catalogTitles,
        ArtistState.isArtistLoading,
        Settings.shared.lastResolvedContentLanguage,
        LayoutUtils.contentRefreshKey,
    ) {
        if (!ArtistState.isArtistLoading) {
            viewModel.load(catalogTitles, force = LayoutUtils.contentRefreshKey != handledRefreshKey)
            handledRefreshKey = LayoutUtils.contentRefreshKey
        }
    }
    val photoActions =
        remember(artistName) {
            ArtistPhotoActions(
                share = { AppState.shareLink(it, artistName) },
                save = { saveArtistPhoto(it, artistName) },
                showMessage = { message -> AppState.scope.launch { AppState.snackbarHostState.showSnackbar(message) } },
            )
        }
    AboutArtistContent(
        artistName = artistName,
        info = ArtistState.artistData["header"]?.firstOrNull() as? ArtistItem ?: initialInfo,
        uiState = uiState,
        photoActions = photoActions,
        onBackClick = { navigator.goBack() },
    )
}
