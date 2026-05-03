package com.rk.timetogo.presentation.rewards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rk.timetogo.domain.model.OwnedReward
import com.rk.timetogo.domain.model.Reward
import com.rk.timetogo.domain.usecase.GetSavedCurrentTimerTimeUseCase
import com.rk.timetogo.domain.usecase.rewards.AddRewardUseCase
import com.rk.timetogo.domain.usecase.rewards.BuyRewardResult
import com.rk.timetogo.domain.usecase.rewards.BuyRewardUseCase
import com.rk.timetogo.domain.usecase.rewards.DeleteOwnedRewardUseCase
import com.rk.timetogo.domain.usecase.rewards.DeleteRewardUseCase
import com.rk.timetogo.domain.usecase.rewards.GetOwnedRewardsUseCase
import com.rk.timetogo.domain.usecase.rewards.GetRewardsUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RewardsViewModel(
    getRewardsUseCase: GetRewardsUseCase,
    getOwnedRewardsUseCase: GetOwnedRewardsUseCase,
    private val addRewardUseCase: AddRewardUseCase,
    private val deleteRewardUseCase: DeleteRewardUseCase,
    private val deleteOwnedRewardUseCase: DeleteOwnedRewardUseCase,
    private val buyRewardUseCase: BuyRewardUseCase,
    private val getSavedCurrentTimerTimeUseCase: GetSavedCurrentTimerTimeUseCase
) : ViewModel() {

    private val balanceMinutesFlow = MutableStateFlow(0L)

    val uiState: StateFlow<RewardsUiState> = combine(
        getRewardsUseCase(),
        getOwnedRewardsUseCase(),
        balanceMinutesFlow
    ) { rewards, ownedRewards, balanceMinutes ->
        RewardsUiState(
            balanceMinutes = balanceMinutes,
            rewards = rewards,
            ownedRewards = ownedRewards
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RewardsUiState()
    )

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events

    init {
        refreshBalance()
    }

    fun refreshBalance() {
        viewModelScope.launch {
            val balanceMillis = getSavedCurrentTimerTimeUseCase()
            balanceMinutesFlow.value = balanceMillis / 60_000L
        }
    }

    fun addReward(title: String, priceMinutes: Int?) {
        val cleanTitle = title.trim()

        if (cleanTitle.isBlank()) {
            sendMessage("Введи назву нагороди")
            return
        }

        if (priceMinutes == null || priceMinutes <= 0) {
            sendMessage("Ціна має бути більшою за 0")
            return
        }

        viewModelScope.launch {
            addRewardUseCase(cleanTitle, priceMinutes)
            _events.emit("Нагороду додано")
        }
    }

    fun buyReward(reward: Reward) {
        viewModelScope.launch {
            when (buyRewardUseCase(reward)) {
                is BuyRewardResult.NotEnoughMinutes -> {
                    _events.emit("Недостатньо хвилин")
                }

                is BuyRewardResult.Success -> {
                    refreshBalance()
                    _events.emit("Куплено: ${reward.title}")
                }
            }
        }
    }

    fun useReward(ownedReward: OwnedReward) {
        viewModelScope.launch {
            deleteOwnedRewardUseCase(ownedReward.id)
            _events.emit("Використано: ${ownedReward.title}")
        }
    }

    fun deleteReward(reward: Reward) {
        viewModelScope.launch {
            deleteRewardUseCase(reward.id)
            _events.emit("Нагороду видалено")
        }
    }

    fun deleteOwnedReward(ownedReward: OwnedReward) {
        viewModelScope.launch {
            deleteOwnedRewardUseCase(ownedReward.id)
            _events.emit("Бонус видалено")
        }
    }

    private fun sendMessage(message: String) {
        viewModelScope.launch {
            _events.emit(message)
        }
    }
}