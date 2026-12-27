package com.simplymusic.shared.listentogether.network

import com.simplymusic.listentogether.codec.MessageCodec

internal actual fun createListenTogetherMessageCodec(): ListenTogetherMessageCodec = MessageCodec()
