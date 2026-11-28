package com.lifeos.app.feature.dashboard

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.app.core.util.ImportantDateUi
import com.lifeos.app.core.util.nextBirthday
import com.lifeos.app.core.util.today
import com.lifeos.app.core.util.toLocalDate
import com.lifeos.app.data.local.entity.CalendarEventEntity
import com.lifeos.app.data.local.entity.ImportantDateEntity
import com.lifeos.app.data.local.entity.LearningTrackEntity
import com.lifeos.app.data.local.entity.MilestoneEntity
import com.lifeos.app.data.local.entity.ProjectEntity
import com.lifeos.app.data.local.entity.StockHoldingEntity
import com.lifeos.app.data.local.entity.StockTransactionEntity
import com.lifeos.app.data.local.entity.TaskEntity
import com.lifeos.app.data.local.entity.TaskStatus
import com.lifeos.app.data.local.entity.TransactionEntity
import com.lifeos.app.data.local.entity.WorkItemEntity
import com.lifeos.app.data.local.entity.WorkStatus
import com.lifeos.app.data.preferences.AppPreferences
import com.lifeos.app.data.preferences.PreferencesRepository
import com.lifeos.app.data.remote.stock.StockQuote
import com.lifeos.app.data.remote.stock.StockQuoteRepository
import com.lifeos.app.data.remote.weather.WeatherApi
import com.lifeos.app.data.remote.weather.WeatherCache
import com.lifeos.app.data.remote.weather.WeatherData
import com.lifeos.app.domain.repository.CalendarRepository
import com.lifeos.app.domain.repository.FinanceRepository
import com.lifeos.app.domain.repository.ImportantDateRepository
import com.lifeos.app.domain.repository.InvestmentRepository
import com.lifeos.app.domain.repository.LearningRepository
import com.lifeos.app.domain.repository.ProjectRepository
import com.lifeos.app.domain.repository.TaskRepository
import com.lifeos.app.domain.repository.WorkRepository
import com.lifeos.app.domain.usecase.finance.FinanceCalculator
import com.lifeos.app.domain.usecase.finance.FinanceTotals
import com.lifeos.app.domain.usecase.investment.InvestmentCalculator
import com.lifeos.app.domain.usecase.investment.InvestmentPosition
import com.lifeos.app.domain.usecase.progress.ProgressCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import kotlin.math.roundToLong

data class HoldingSnapshot(
    val holding: StockHoldingEntity,
    val position: InvestmentPosition,
    val quote: StockQuote?,
    val value: Double
)

data class DashboardTotals(
    val marketValue: Double = 0.0,
    val cost: Double = 0.0,
    val unrealized: Double = 0.0,
    val realized: Double = 0.0
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    taskRepository: TaskRepository,
    workRepository: WorkRepository,
    importantDateRepository: ImportantDateRepository,
    financeRepository: FinanceRepository,
    learningRepository: LearningRepository,
    calendarRepository: CalendarRepository,
    investmentRepository: InvestmentRepository,
    projectRepository: ProjectRepository,
    preferencesRepository: PreferencesRepository,
    private val weatherApi: WeatherApi,
    private val weatherCache: WeatherCache,
    private val stockQuoteRepository: StockQuoteRepository
) : ViewModel() {

    var preferences by mutableStateOf(AppPreferences())
        private set
    var tasks by mutableStateOf<List<TaskEntity>>(emptyList())
        private set
    var works by mutableStateOf<List<WorkItemEntity>>(emptyList())
        private set
    var milestones by mutableStateOf<List<MilestoneEntity>>(emptyList())
        private set
    var importantDates by mutableStateOf<List<ImportantDateEntity>>(emptyList())
        private set
    var transactions by mutableStateOf<List<TransactionEntity>>(emptyList())
        private set
    var learningTracks by mutableStateOf<List<LearningTrackEntity>>(emptyList())
        private set
    var events by mutableStateOf<List<CalendarEventEntity>>(emptyList())
        private set
    var holdings by mutableStateOf<List<StockHoldingEntity>>(emptyList())
        private set
    var stockTransactions by mutableStateOf<List<StockTransactionEntity>>(emptyList())
        private set
    var projects by mutableStateOf<List<ProjectEntity>>(emptyList())
        private set

    var weather by mutableStateOf<WeatherData?>(null)
        private set
    var weatherLoading by mutableStateOf(false)
        private set
    var weatherError by mutableStateOf(false)
        private set

    var quotes by mutableStateOf<Map<String, StockQuote>>(emptyMap())
        private set
    var pricesRefreshing by mutableStateOf(false)
        private set
    var priceError by mutableStateOf(false)
        private set

    private var lastWeatherKey: String? = null
    private var pricesStarted = false

    val activeTasks: List<TaskEntity>
        get() = tasks.filter { it.status == TaskStatus.TODO || it.status == TaskStatus.IN_PROGRESS }
    val activeWorks: List<WorkItemEntity>
        get() = works.filter { it.status == WorkStatus.ACTIVE }
    val productivity: Float get() = ProgressCalculator.taskProgress(tasks)
    val learningProgress: Float get() = ProgressCalculator.learningProgress(learningTracks)

    val financeTotals: FinanceTotals get() = FinanceCalculator.totals(transactions)
    val lastSevenDays get() = FinanceCalculator.lastDays(transactions, 7)

    val upcomingEvents: List<CalendarEventEntity>
        get() {
            val now = System.currentTimeMillis()
            return events.filter { it.endAt >= now }.sortedBy { it.startAt }.take(3)
        }

    val nearestImportantDate: ImportantDateUi?
        get() {
            val current = today()
            return importantDates
                .map {
                    val next = nextBirthday(it.date, current)
                    ImportantDateUi(it, next, ChronoUnit.DAYS.between(current, next))
                }
                .minByOrNull { it.daysUntil }
        }

    val nearestBirthday: ImportantDateUi?
        get() {
            val current = today()
            return importantDates
                .map {
                    val next = nextBirthday(it.date, current)
                    ImportantDateUi(it, next, ChronoUnit.DAYS.between(current, next))
                }
                .filter { it.daysUntil >= 0 }
                .minByOrNull { it.daysUntil }
        }

    val taskStatusCounts: Map<TaskStatus, Int>
        get() = tasks.groupingBy { it.status }.eachCount()

    val topWork: WorkItemEntity?
        get() = activeWorks.firstOrNull() ?: works.firstOrNull()

    val projectCount: Int get() = projects.count { it.status.name == "IN_PROGRESS" }

    val positions: Map<String, InvestmentPosition>
        get() = stockTransactions.groupBy { it.holdingId }
            .mapValues { (_, items) -> InvestmentCalculator.calculate(items) }

    val portfolioTotals: DashboardTotals
        get() {
            var marketValue = 0.0
            var cost = 0.0
            var unrealized = 0.0
            var realized = 0.0
            holdings.forEach { holding ->
                val position = positions[holding.id] ?: InvestmentPosition(0, 0.0, 0.0)
                cost += position.totalCost
                realized += position.realizedPl
                val quote = quotes[holding.ticker.trim().uppercase()]
                val price = quote?.price ?: position.averagePrice
                marketValue += price * position.shares
                if (quote != null) {
                    unrealized += (quote.price - position.averagePrice) * position.shares
                }
            }
            return DashboardTotals(marketValue, cost, unrealized, realized)
        }

    val topHoldings: List<HoldingSnapshot>
        get() = holdings.map { holding ->
            val position = positions[holding.id] ?: InvestmentPosition(0, 0.0, 0.0)
            val quote = quotes[holding.ticker.trim().uppercase()]
            val price = quote?.price ?: position.averagePrice
            HoldingSnapshot(holding, position, quote, price * position.shares)
        }.filter { it.position.lots > 0 }.sortedByDescending { it.value }.take(3)

    val createdCompletedBars: List<Triple<String, Int, Int>>
        get() {
            val current = today()
            val dates = (6 downTo 0).map { current.minusDays(it.toLong()) }
            return dates.map { date ->
                val created = tasks.count { it.createdAt.toLocalDate() == date }
                val completed = tasks.count {
                    it.completedAt?.toLocalDate() == date
                }
                Triple(date.dayOfMonth.toString(), created, completed)
            }
        }

    init {
        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                preferences = prefs
                val key = "${prefs.weatherLatitude},${prefs.weatherLongitude}"
                if (key != lastWeatherKey) {
                    lastWeatherKey = key
                    val cached = weatherCache.get(prefs.weatherLatitude, prefs.weatherLongitude)
                    if (cached != null) {
                        weather = cached
                        weatherError = false
                        weatherLoading = false
                    } else {
                        weather = null
                        loadWeather(prefs.weatherLatitude, prefs.weatherLongitude)
                    }
                }
            }
        }
        viewModelScope.launch { taskRepository.observeAll().collect { tasks = it } }
        viewModelScope.launch { workRepository.observeAll().collect { works = it } }
        viewModelScope.launch { workRepository.observeAllMilestones().collect { milestones = it } }
        viewModelScope.launch { importantDateRepository.observeAll().collect { importantDates = it } }
        viewModelScope.launch { financeRepository.observeAll().collect { transactions = it } }
        viewModelScope.launch { learningRepository.observeAll().collect { learningTracks = it } }
        viewModelScope.launch { calendarRepository.observeEvents().collect { events = it } }
        viewModelScope.launch { projectRepository.observeAll().collect { projects = it } }
        viewModelScope.launch {
            investmentRepository.observeHoldings().collect {
                holdings = it
                if (it.isNotEmpty() && !pricesStarted) {
                    pricesStarted = true
                    refreshPrices()
                }
            }
        }
        viewModelScope.launch {
            investmentRepository.observeAllTransactions().collect { stockTransactions = it }
        }
        viewModelScope.launch {
            stockQuoteRepository.quotes.collect { quotes = it }
        }
    }

    private fun loadWeather(latitude: Double, longitude: Double) {
        if (weatherLoading) return
        weatherLoading = true
        weatherError = false
        viewModelScope.launch {
            val data = weatherApi.getWeather(latitude, longitude)
            if (data != null) {
                weatherCache.put(latitude, longitude, data)
            }
            weather = data
            weatherError = data == null
            weatherLoading = false
        }
    }

    fun refreshWeather() {
        val prefs = preferences
        weatherLoading = false
        loadWeather(prefs.weatherLatitude, prefs.weatherLongitude)
    }

    fun refreshPrices() {
        if (pricesRefreshing) return
        val snapshot = holdings
        if (snapshot.isEmpty()) return
        pricesRefreshing = true
        viewModelScope.launch {
            val result = stockQuoteRepository.refresh(snapshot)
            quotes = result
            priceError = snapshot.all { result[it.ticker.trim().uppercase()] == null }
            pricesRefreshing = false
        }
    }

    fun milestoneProgressFor(workId: String): Float =
        ProgressCalculator.milestoneProgress(milestones.filter { it.workItemId == workId })

    fun milestoneSummary(workId: String): Pair<Int, Int> {
        val items = milestones.filter { it.workItemId == workId }
        return items.count { it.isCompleted } to items.size
    }
}
