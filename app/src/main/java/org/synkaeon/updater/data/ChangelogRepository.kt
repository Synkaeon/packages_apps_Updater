/*
 * SPDX-FileCopyrightText: 2026 PixelOS
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.synkaeon.updater.data

import android.content.Context
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.synkaeon.updater.R
import org.synkaeon.updater.deviceinfo.DeviceInfoUtils

sealed interface ChangelogState {
    data object Idle : ChangelogState

    data object Loading : ChangelogState

    data class Loaded(val markdown: String) : ChangelogState

    data object Error : ChangelogState
}

/** Fetches the plain text changelog the OTA server publishes for the device. */
class ChangelogRepository(private val context: Context) {
    private val client =
        OkHttpClient.Builder().callTimeout(10, TimeUnit.SECONDS).followRedirects(false).build()

    @Volatile private var cachedKey: String? = null

    @Volatile private var cachedMarkdown: String? = null

    suspend fun fetchChangelog(update: Update): String = fetchChangelog(update.downloadId)

    /** The server keeps the latest release, which is the running build when it is up to date. */
    suspend fun fetchCurrentChangelog(): String =
        fetchChangelog("current-${DeviceInfoUtils.buildDateTimestamp}")

    /** The first lines of the changelog as plain text, short enough for a notification. */
    suspend fun fetchPreview(): String =
        withContext(Dispatchers.IO) {
            val device = DeviceInfoUtils.device
            require(device.isNotBlank()) { "Missing ro.synkaeon.device" }

            fetch(context.getString(R.string.menu_changelog_url, device))
                .lineSequence()
                .map { it.trim() }
                .filter { line -> line.any { it.isLetterOrDigit() } }
                .take(MAX_PREVIEW_LINES)
                .joinToString("\n")
        }

    private suspend fun fetchChangelog(id: String): String =
        withContext(Dispatchers.IO) {
            val device = DeviceInfoUtils.device
            require(device.isNotBlank()) { "Missing ro.synkaeon.device" }

            val key = "$device/$id"
            if (cachedKey == key) {
                cachedMarkdown?.let {
                    return@withContext it
                }
            }

            val url = context.getString(R.string.menu_changelog_url, device)
            val lines = fetch(url).trimEnd().lines()
            val markdown =
                toMarkdown(
                    lines = lines.take(MAX_LINES),
                    truncated = lines.size > MAX_LINES,
                    url = url,
                )
            // Keep asking while there is none, it can be published after the build.
            if (markdown.isNotEmpty()) {
                cachedMarkdown = markdown
                cachedKey = key
            }
            markdown
        }

    private fun fetch(url: String): String {
        require(url.startsWith("https://")) { "Changelog URL must use HTTPS" }

        return client.newCall(Request.Builder().url(url).build()).execute().use { response ->
            if (response.code == HTTP_NOT_FOUND) {
                return@use ""
            }
            if (!response.isSuccessful) {
                throw IOException("Unexpected changelog HTTP status: ${response.code}")
            }
            val body = response.body ?: throw IOException("Empty changelog response")
            val contentLength = body.contentLength()
            if (contentLength > MAX_RESPONSE_BYTES) {
                throw IOException("Changelog response is too large: $contentLength bytes")
            }
            val bytes = body.source().readByteArray(MAX_RESPONSE_BYTES + 1)
            if (bytes.size > MAX_RESPONSE_BYTES) {
                throw IOException("Changelog response exceeds $MAX_RESPONSE_BYTES bytes")
            }
            bytes.decodeToString()
        }
    }

    // The changelog is plain text, so keep its line breaks and don't let Markdown reinterpret it.
    private fun toMarkdown(lines: List<String>, truncated: Boolean, url: String): String =
        buildString {
                lines.forEach { append(it.trimEnd().escapeMarkdown()).append("  \n") }

                if (truncated) {
                    append("\n[")
                        .append(context.getString(R.string.changelog_view_all))
                        .append("](")
                        .append(url)
                        .append(")\n")
                }
            }
            .trim()

    private fun String.escapeMarkdown() = buildString {
        this@escapeMarkdown.forEach {
            if (it in MARKDOWN_SPECIAL_CHARS) {
                append('\\')
            }
            append(it)
        }
    }

    private companion object {
        const val HTTP_NOT_FOUND = 404
        const val MAX_LINES = 200
        const val MAX_PREVIEW_LINES = 10
        const val MAX_RESPONSE_BYTES = 256L * 1024L

        const val MARKDOWN_SPECIAL_CHARS = "\\`*_{}[]()<>#+-.!|~="
    }
}
