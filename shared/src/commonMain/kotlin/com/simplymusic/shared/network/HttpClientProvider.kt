package com.simplymusic.shared.network

import io.ktor.client.HttpClient

expect fun createHttpClient(): HttpClient
