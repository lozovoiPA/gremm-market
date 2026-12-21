package com.implus.gremmarket.ui.appsinfo

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.implus.gremmarket.R
import com.implus.gremmarket.TextSecondary
import com.implus.gremmarket.badgeSmall
import com.implus.gremmarket.ui.components.ActionIcon
import com.implus.gremmarket.ui.deviceapps.AppInfo
import com.implus.gremmarket.ui.deviceapps.DownloadState
import com.implus.gremmarket.ui.deviceapps.applist.AppDownloadIndication
import kotlin.math.max

@Composable
fun AppsListRow(
    appId: Int,
    app: AppInfo,
    viewState: AppsListViewState,
    modifier: Modifier = Modifier
) {
    val downloadState = viewState.activeDownloads[appId]

    val cornerRadius = if (downloadState != null) 7.dp else 14.dp
    val shadow = Shadow(
        radius = 2.dp,
        spread = 0.dp,
        color = colorResource(R.color.Shadow),
        offset = DpOffset(x = (-1).dp, 1.dp)
    )
    val containerSize = if (downloadState != null) 21.dp else 42.dp
    val iconFontSize = if (downloadState != null) 14.sp else 21.sp

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp, horizontal = 12.dp)
            .heightIn(min = 60.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(42.dp),
            contentAlignment = Alignment.Center
        ) {
            if (downloadState != null) {
                AppDownloadIndication(downloadState)
            }
            Box(
                Modifier
                    .size(containerSize)
                    .dropShadow(
                        shape = RoundedCornerShape(cornerRadius),
                        shadow = shadow
                    )
                    .background(color = app.iconBgColor, shape = RoundedCornerShape(cornerRadius)),
                contentAlignment = Alignment.Center
            ) {
                Text(app.icon, fontSize = iconFontSize)
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(
            Modifier
                .weight(1f)
                .padding(vertical = 6.dp)
        ) {
            Text(
                text = app.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (downloadState != null) {
                val badgeText = when (downloadState.downloadState) {
                    DownloadState.RETRIEVAL -> "Подождите..."
                    DownloadState.DOWNLOAD -> "${(max(downloadState.progress * 100, 1f)).toInt()}% из ${app.size}"
                    DownloadState.INSTALLING -> "Идет установка..."
                    else -> "Подождите..."
                }
                Spacer(modifier = Modifier.height(4.dp))
                Badge(
                    containerColor = colorResource(R.color.DeviceAppsBottomBarBlue)
                ) {
                    Text(
                        text = badgeText,
                        style = badgeSmall,
                        modifier = Modifier.padding(vertical = 2.dp, horizontal = 4.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(app.size, maxLines = 1, style = badgeSmall)

                    if (app.lastUpdated.isNotEmpty() && app.installed) {
                        Spacer(modifier = Modifier.width(5.dp))
                        Box(
                            modifier = Modifier
                                .size(3.dp)
                                .clip(CircleShape)
                                .background(TextSecondary)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Обновлено ${app.lastUpdated}", maxLines = 1, style = badgeSmall)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        if (downloadState != null) {
            ActionIcon(
                icon = Icons.Default.Close,
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .clickable(
                        onClick = { viewState.cancelDownload(appId) },
                        indication = ripple(color = colorResource(R.color.ClickRippleGray)),
                        interactionSource = remember { MutableInteractionSource() },
                        role = Role.Button
                    )
            )
        } else if (app.installed) {
            OutlinedButton(
                onClick = { },
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                    brush = SolidColor(Color.LightGray)
                ),
                modifier = Modifier.height(34.dp)
            ) {
                Text(
                    text = "Открыть",
                    fontSize = 13.sp,
                    color = colorResource(R.color.MarketBlue)
                )
            }
        } else {
            Button(
                onClick = { viewState.startDownload(appId) },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(R.color.MarketBlue),
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                modifier = Modifier.height(34.dp)
            ) {
                Text(
                    text = "Установить",
                    fontSize = 13.sp
                )
            }
        }
    }
}
