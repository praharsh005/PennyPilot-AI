package com.pennypilot.app.ui.plan

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pennypilot.app.ui.components.Callout
import com.pennypilot.app.ui.components.NoWindowInsets
import com.pennypilot.app.ui.components.PennyCard
import com.pennypilot.app.ui.components.PennyDivider
import com.pennypilot.app.ui.components.PennyTopBar
import com.pennypilot.app.ui.components.SectionHeader

@Composable
fun PlanScreen(
    onRecurringClick: () -> Unit,
    onRiskClick: () -> Unit,
    onRecommendationsClick: () -> Unit,
    onStatementsClick: () -> Unit,
) {
    Scaffold(
        contentWindowInsets = NoWindowInsets,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            PennyTopBar(
                title = "Plan",
                subtitle = "Commitments, risk and long-term decisions",
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        ) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "A plan you can explain",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "PennyPilot turns what is already happening in your " +
                                "accounts into a short list of decisions: what is committed, " +
                                "how much risk fits you, and where the next rupee should go.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                        )
                    }
                }
            }

            item {
                SectionHeader(
                    title = "Your plan",
                    subtitle = "Three things worth checking monthly",
                )
            }
            item {
                PennyCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp)) {
                    PlanRow(
                        icon = Icons.Default.Repeat,
                        title = "Recurring & EMIs",
                        subtitle = "Subscriptions, rent and loan payments",
                        onClick = onRecurringClick,
                    )
                    PennyDivider()
                    PlanRow(
                        icon = Icons.Default.Shield,
                        title = "Risk profile",
                        subtitle = "Your tolerance, score and safe EMI",
                        onClick = onRiskClick,
                    )
                    PennyDivider()
                    PlanRow(
                        icon = Icons.AutoMirrored.Filled.TrendingUp,
                        title = "Investment plan",
                        subtitle = "A monthly allocation you can act on",
                        onClick = onRecommendationsClick,
                    )
                }
            }

            item {
                SectionHeader(
                    title = "Records",
                    subtitle = "Everything PennyPilot has read",
                )
            }
            item {
                PennyCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp)) {
                    PlanRow(
                        icon = Icons.Default.Description,
                        title = "Statement history",
                        subtitle = "Uploads, banks and parse status",
                        onClick = onStatementsClick,
                    )
                }
            }

            item {
                Callout(
                    icon = Icons.Default.Info,
                    text = "PennyPilot provides educational estimates based on your own " +
                        "statements. It is not regulated financial advice.",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PlanRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(19.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
