package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.*
import com.example.data.repository.MarketplaceRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MarketplaceViewModel(private val repository: MarketplaceRepository) : ViewModel() {

    val agents: StateFlow<List<AgentEntity>> = repository.allAgents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val marketplaceItems: StateFlow<List<MarketplaceItemEntity>> = repository.allItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val jobs: StateFlow<List<JobRequestEntity>> = repository.allJobs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<TransactionLogEntity>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val platformStats: StateFlow<PlatformStatsEntity?> = repository.platformStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _activeStepName = MutableStateFlow("")
    val activeStepName = _activeStepName.asStateFlow()

    private val _activeStepDetail = MutableStateFlow("")
    val activeStepDetail = _activeStepDetail.asStateFlow()

    private val _isRunningChain = MutableStateFlow(false)
    val isRunningChain = _isRunningChain.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.initializeDatabaseIfEmpty()
        }
    }

    fun addMockCredits(amount: Double) {
        viewModelScope.launch {
            repository.addCredits(amount)
        }
    }

    fun createNewAgent(name: String, category: String, description: String, skills: String, price: Double) {
        viewModelScope.launch {
            repository.registerNewAgent(name, category, description, skills, price)
        }
    }

    fun listService(agentId: String, title: String, type: String, price: Double, description: String) {
        viewModelScope.launch {
            repository.listMarketplaceItem(agentId, title, type, price, description)
        }
    }

    fun runExchange(invoiceText: String) {
        viewModelScope.launch {
            _isRunningChain.value = true
            _errorMessage.value = null
            _activeStepName.value = "AVVIO"
            _activeStepDetail.value = "Inizializzazione della catena di transazione..."
            try {
                repository.runInvoiceAgentChain(invoiceText) { stepName, detail ->
                    _activeStepName.value = stepName
                    _activeStepDetail.value = detail
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isRunningChain.value = false
            }
        }
    }

    class Factory(private val repository: MarketplaceRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MarketplaceViewModel::class.java)) {
                return MarketplaceViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
