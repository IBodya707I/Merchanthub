package com.example.merchant_hub.domain.usecase

import com.example.merchant_hub.domain.repository.SavedOrdersRepository
import kotlinx.coroutines.flow.Flow

class ObserveSavedOrderIdsUseCase(
    private val repository: SavedOrdersRepository
) {
    operator fun invoke(): Flow<Set<String>> = repository.observeSavedOrderIds()
}
