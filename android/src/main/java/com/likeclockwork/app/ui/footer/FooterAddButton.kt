package com.likeclockwork.app.ui.footer

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.likeclockwork.app.ui.HStack
import com.likeclockwork.app.ui.H_PADDING_HALF
import com.likeclockwork.app.ui.c
import com.likeclockwork.app.ui.icons.AppIcon
import com.likeclockwork.app.ui.icons.AppIcons
import com.likeclockwork.app.ui.squircleShape

@Composable
fun FooterAddButton(
    text: String,
    onClick: () -> Unit,
) {

    HStack(
        modifier = Modifier
            .clip(squircleShape)
            .clickable {
                onClick()
            }
            .padding(horizontal = H_PADDING_HALF, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {

        AppIcon(
            icon = AppIcons.add,
            contentDescription = text,
            tint = c.blue,
            size = 20.dp,
        )

        Text(
            text = text,
            modifier = Modifier
                .padding(start = 8.dp),
            color = c.blue,
            fontWeight = FontWeight.Bold,
        )
    }
}
