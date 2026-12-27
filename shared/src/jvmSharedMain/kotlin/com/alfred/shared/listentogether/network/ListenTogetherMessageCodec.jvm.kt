package com.alfred.shared.listentogether.network

import com.alfred.listentogether.codec.MessageCodec

internal actual fun createListenTogetherMessageCodec(): ListenTogetherMessageCodec = MessageCodec()
