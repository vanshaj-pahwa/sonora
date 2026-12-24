package app.vanshajpahwa.sonora.viewModel

import androidx.lifecycle.viewModelScope
import app.vanshajpahwa.domain.data.model.home.chart.Chart
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.repository.HomeRepository
import app.vanshajpahwa.domain.utils.Resource
import app.vanshajpahwa.sonora.viewModel.base.BaseViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Backs the Charts page: the chart for the user's region and the global one, one at a time.
 *
 * The region comes from the content location setting rather than a picker of its own, so the page
 * shows the same country the rest of the app is already tuned to.
 */
class ChartsViewModel(
    private val homeRepository: HomeRepository,
    private val dataStoreManager: DataStoreManager,
) : BaseViewModel() {
    private val _regions = MutableStateFlow<List<String>>(emptyList())
    val regions: StateFlow<List<String>> = _regions.asStateFlow()

    private val _selected = MutableStateFlow<String?>(null)
    val selected: StateFlow<String?> = _selected.asStateFlow()

    private val _chart = MutableStateFlow<Chart?>(null)
    val chart: StateFlow<Chart?> = _chart.asStateFlow()

    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private var job: Job? = null

    init {
        viewModelScope.launch {
            val local = supportedChartRegion(dataStoreManager.location.first())
            _regions.value = if (local == GLOBAL) listOf(GLOBAL) else listOf(local, GLOBAL)
            select(_regions.value.first())
        }
    }

    fun select(region: String) {
        if (_selected.value == region && _chart.value != null) return
        _selected.value = region
        job?.cancel()
        job =
            viewModelScope.launch {
                _loading.value = true
                homeRepository.getChartData(region).collect { result ->
                    _chart.value = (result as? Resource.Success)?.data
                    _loading.value = false
                }
            }
    }

    companion object {
        const val GLOBAL = "ZZ"
    }
}
