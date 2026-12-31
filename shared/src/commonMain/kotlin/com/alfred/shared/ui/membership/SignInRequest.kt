package com.alfred.shared.ui.membership

import kotlinx.coroutines.flow.MutableStateFlow

/** Set by shared screens; each platform opens its own Google sign-in and resets it. */
object SignInRequest {
    val pending = MutableStateFlow(false)
}
