/*
 * SPDX-FileCopyrightText: Synkaeon
 * SPDX-License-Identifier: Apache-2.0
 */

package org.synkaeon.updater.ui

import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.synkaeon.updater.R

/** The Synkaeon logo, in the wallpaper colors when that is turned on in Aeon Lab. */
@Composable
fun BrandName(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val themed = remember {
        Settings.System.getInt(context.contentResolver, "synkaeon_themed_logo", 0) != 0
    }
    Image(
        painter = painterResource(
            if (themed) R.drawable.synkaeon_logo_themed else R.drawable.synkaeon_logo
        ),
        contentDescription = stringResource(R.string.brand_name),
        modifier = modifier.heightIn(max = 64.dp),
        contentScale = ContentScale.Fit,
    )
}
