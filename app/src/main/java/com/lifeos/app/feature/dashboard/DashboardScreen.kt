package com.lifeos.app.feature.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lifeos.app.core.navigation.AppRoutes
import com.lifeos.app.feature.dashboard.components.AgendaWidget
import com.lifeos.app.feature.dashboard.components.BirthdayWidget
import com.lifeos.app.feature.dashboard.components.FinanceOverviewCard
import com.lifeos.app.feature.dashboard.components.HeroSection
import com.lifeos.app.feature.dashboard.components.InvestmentWidget
import com.lifeos.app.feature.dashboard.components.MilestoneWidget
import com.lifeos.app.feature.dashboard.components.ProductivityCard
import com.lifeos.app.feature.dashboard.components.StatsGrid

@Composable
fun DashboardScreen(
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
            HeroSection(
                userName = viewModel.preferences.userName,
                city = viewModel.preferences.weatherCity,
                weather = viewModel.weather,
                weatherLoading = viewModel.weatherLoading,
                weatherError = viewModel.weatherError,
                onRefreshWeather = viewModel::refreshWeather,
                onProfile = { onNavigate(AppRoutes.SETTINGS) }
            )
        }
        item {
            StatsGrid(
                activeTasks = viewModel.activeTasks.size,
                activeWorks = viewModel.activeWorks.size,
                learningProgress = viewModel.learningProgress,
                nearestBirthday = viewModel.nearestBirthday,
                onTasks = { onNavigate(AppRoutes.TASKS) },
                onWork = { onNavigate(AppRoutes.WORK) },
                onLearning = { onNavigate(AppRoutes.LEARNING) },
                onBirthdays = { onNavigate(AppRoutes.BIRTHDAYS) }
            )
        }
        item {
            FinanceOverviewCard(
                totals = viewModel.financeTotals,
                days = viewModel.lastSevenDays,
                onSeeAll = { onNavigate(AppRoutes.FINANCE) }
            )
        }
        item { ProductivityCard(viewModel) }
        item {
            AgendaWidget(
                events = viewModel.upcomingEvents,
                onSeeAll = { onNavigate(AppRoutes.CALENDAR) }
            )
        }
        item {
            BirthdayWidget(
                entry = viewModel.nearestBirthday,
                onSeeAll = { onNavigate(AppRoutes.BIRTHDAYS) }
            )
        }
        item {
            val work = viewModel.topWork
            val summary = work?.let { viewModel.milestoneSummary(it.id) } ?: (0 to 0)
            MilestoneWidget(
                workName = work?.name,
                progress = work?.let { viewModel.milestoneProgressFor(it.id) } ?: 0f,
                completed = summary.first,
                total = summary.second,
                onOpenWork = work?.let { item ->
                    { onNavigate(AppRoutes.workDetail(item.id)) }
                }
            )
        }
        item {
            InvestmentWidget(
                totals = viewModel.portfolioTotals,
                holdings = viewModel.topHoldings,
                hasPriceError = viewModel.priceError,
                onSeeAll = { onNavigate(AppRoutes.INVESTMENTS) }
            )
        }
        item { Spacer(Modifier.height(84.dp)) }
    }
}
