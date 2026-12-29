/*
 * SPDX-FileCopyrightText: The Synkaeon Project
 * SPDX-License-Identifier: Apache-2.0
 */

@file:OptIn(ExperimentalSerializationApi::class)

package org.synkaeon.updater.data.source.network

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonIgnoreUnknownKeys
import org.synkaeon.updater.data.SupportInfo

@Suppress("PROVIDED_RUNTIME_TOO_LOW")
@Serializable
@JsonIgnoreUnknownKeys
data class NetworkDevices(
    @SerialName("response") val response: List<NetworkDevice>,
)

@Suppress("PROVIDED_RUNTIME_TOO_LOW")
@Serializable
@JsonIgnoreUnknownKeys
data class NetworkDevice(
    @SerialName("firmware") val firmware: String? = null,
    @SerialName("forum") val forum: String? = null,
    @SerialName("maintainer") val maintainer: String? = null,
    @SerialName("paypal") val paypal: String? = null,
)

fun NetworkDevice.toSupportInfo() = SupportInfo(
    maintainer = maintainer?.takeIf { it.isNotBlank() },
    forum = forum?.takeIf { it.isNotBlank() },
    firmware = firmware?.takeIf { it.isNotBlank() },
    paypal = paypal?.takeIf { it.isNotBlank() },
)
