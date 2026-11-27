package com.lifeos.app.feature.insights

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lifeos.app.core.designsystem.component.LifeOSCard
import com.lifeos.app.core.designsystem.component.LifeOSProgressBar
import com.lifeos.app.core.designsystem.component.ScreenTitle
import com.lifeos.app.core.navigation.AppRoutes
import com.lifeos.app.core.util.formatRupiah
import com.lifeos.app.feature.dashboard.DashboardViewModel
import com.lifeos.app.feature.dashboard.components.FinanceOverviewCard
import com.lifeos.app.feature.dashboard.components.InvestmentWidget
import com.lifeos.app.feature.dashboard.components.ProductivityCard
import kotlin.math.roundToLong

@Composable
fun InsightsScreen(
    onNavigate: (String) -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    LaunchedEffect(Unit) {
        if (viewModel.holdings.isNotEmpty()) viewModel.refreshPrices()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenTitle(
                title = "Insights",
                subtitle = "Ringkasan produktivitas, keuangan, dan pertumbuhan"
            )
        }
        item {
            LifeOSCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "Skor produktivitas",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${viewModel.productivity.toInt()}% tugas selesai",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        LifeOSProgressBar(progress = viewModel.productivity)
                    }
                    Spacer(Modifier.width(20.dp))
                    Text(
                        text = "${viewModel.tasks.size}",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "${viewModel.activeTasks.size} tugas aktif • ${viewModel.tasks.count { it.completedAt != null }} selesai",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item { ProductivityCard(viewModel) }
        item {
            FinanceOverviewCard(
                totals = viewModel.financeTotals,
                days = viewModel.lastSevenDays,
                onSeeAll = { onNavigate(AppRoutes.FINANCE) }
            )
        }
        item {
            LifeOSCard {
                Text(
                    text = "Pembelajaran",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${viewModel.learningTracks.size} track aktif",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                LifeOSProgressBar(progress = viewModel.learningProgress)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${viewModel.learningProgress.toInt()}% modul selesai",
                    style = MaterialTheme.typography.labelMedium
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = "${viewModel.learningTracks.sumOf { it.totalModules }} total modul",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${viewModel.learningTracks.sumOf { it.completedModules }} selesai",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
        item {
            InvestmentWidget(
                totals = viewModel.portfolioTotals,
                holdings = viewModel.topHoldings,
                hasPriceError = viewModel.priceError,
                onSeeAll = { onNavigate(AppRoutes.INVESTMENTS) }
            )
        }
        item {
            Text(
                text = "Pintasan",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ShortcutCard("Tugas", Icons.Outlined.TaskAlt, Modifier.weight(1f)) {
                    onNavigate(AppRoutes.TASKS)
                }
                ShortcutCard("Kalender", Icons.Outlined.CalendarMonth, Modifier.weight(1f)) {
                    onNavigate(AppRoutes.CALENDAR)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ShortcutCard("Keuangan", Icons.Outlined.AccountBalanceWallet, Modifier.weight(1f)) {
                    onNavigate(AppRoutes.FINANCE)
                }
                ShortcutCard("Investasi", Icons.Outlined.ShowChart, Modifier.weight(1f)) {
                    onNavigate(AppRoutes.INVESTMENTS)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ShortcutCard("Belajar", Icons.Outlined.School, Modifier.weight(1f)) {
                    onNavigate(AppRoutes.LEARNING)
                }
                ShortcutCard(
                    "Portofolio",
                    Icons.Outlined.ShowChart,
                    Modifier.weight(1f)
                ) {
                    onNavigate(AppRoutes.PROJECTS)
                }
            }
        }
        item {
            Text(
                text = "Total kekayaan tercatat ${formatRupiah((viewModel.portfolioTotals.marketValue + viewModel.financeTotals.balance).roundToLong())}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        item { Spacer(Modifier.height(84.dp)) }
    }
}

@Composable
private fun ShortcutCard(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    LifeOSCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = PaddingValues(12.dp)
    ) {
        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.size(32.dp)
        ) {
            androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}
