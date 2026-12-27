/**
 * SimplyMusic Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.simplymusic.android.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simplymusic.shared.viewmodels.SearchViewModel as SharedSearchViewModel

class SearchViewModel : ViewModel() {
    val shared = SharedSearchViewModel(viewModelScope)
    var hasRequestedInitialFocus = false
}
