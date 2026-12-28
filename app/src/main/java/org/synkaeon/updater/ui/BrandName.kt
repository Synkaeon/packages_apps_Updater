/*
 * SPDX-FileCopyrightText: Synkaeon
 * SPDX-License-Identifier: Apache-2.0
 */

package org.synkaeon.updater.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.synkaeon.updater.R

/** The Synkaeon logo. */
@Composable
fun BrandName(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.synkaeon_logo),
        contentDescription = stringResource(R.string.brand_name),
        modifier = modifier.heightIn(max = 64.dp),
        contentScale = ContentScale.Fit,
    )
}
