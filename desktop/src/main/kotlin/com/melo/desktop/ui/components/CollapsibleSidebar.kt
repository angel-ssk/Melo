package com.melo.desktop.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.melo.desktop.ui.theme.SquircleShape

data class SidebarItem(
    val id: String,
    val label: String,
    val icon: String = "",
    val isHeader: Boolean = false
)

@Composable
fun CollapsibleSidebar(
    items: List<SidebarItem>,
    selected: String,
    expanded: Boolean,
    onSelect: (String) -> Unit,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val width by animateDpAsState(if (expanded) 228.dp else 76.dp)
    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(width)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = if (expanded) 12.dp else 14.dp, vertical = 18.dp)
    ) {
        Row(
            modifier = Modifier
                .clip(SquircleShape)
                .clickable(onClick = onToggle)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MeloIcon(if (expanded) MeloIconName.ChevronLeft else MeloIconName.ChevronRight)
            if (expanded) {
                Spacer(Modifier.width(10.dp))
                Text("Melo", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(22.dp))

        items.forEach { item ->
            if (item.isHeader) {
                Spacer(Modifier.height(12.dp))
                if (expanded) {
                    Text(
                        item.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                    )
                }
                return@forEach
            }
            val active = selected == item.id
            val bg by animateColorAsState(
                if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
            )
            val fg by animateColorAsState(
                if (active) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(bg)
                    .clickable { onSelect(item.id) }
                    .padding(if (expanded) 14.dp else 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MeloIcon(item.icon, tint = fg)
                if (expanded) {
                    Spacer(Modifier.width(14.dp))
                    Text(item.label, color = fg, style = MaterialTheme.typography.labelLarge)
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}
