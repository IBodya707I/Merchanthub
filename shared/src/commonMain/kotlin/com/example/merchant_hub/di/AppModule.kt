package com.example.merchant_hub.di

import com.example.merchant_hub.core.network.HttpClientFactory
import com.example.merchant_hub.core.network.createKSafe
import com.example.merchant_hub.core.security.TokenStorage
import com.example.merchant_hub.core.settings.AppSettings
import com.example.merchant_hub.data.local.MerchantDatabase
import com.example.merchant_hub.data.local.getDatabaseBuilder
import com.example.merchant_hub.data.local.getRoomDatabase
import com.example.merchant_hub.data.remote.AuthApiService
import com.example.merchant_hub.data.remote.LiveMerchantApiService
import com.example.merchant_hub.data.repository.AuthRepositoryImpl
import com.example.merchant_hub.data.repository.MerchantRepositoryImpl
import com.example.merchant_hub.data.repository.OnboardingRepositoryImpl
import com.example.merchant_hub.data.repository.SavedOrdersRepositoryImpl
import com.example.merchant_hub.domain.repository.AuthRepository
import com.example.merchant_hub.domain.repository.MerchantRepository
import com.example.merchant_hub.domain.repository.OnboardingRepository
import com.example.merchant_hub.domain.repository.SavedOrdersRepository
import com.example.merchant_hub.domain.usecase.*
import com.example.merchant_hub.ui.auth.mvi.AuthViewModel
import com.example.merchant_hub.ui.customers.mvi.CustomersViewModel
import com.example.merchant_hub.ui.dashboard.mvi.DashboardViewModel
import com.example.merchant_hub.ui.home.mvi.HomeViewModel
import com.example.merchant_hub.ui.neworder.mvi.NewOrderViewModel
import com.example.merchant_hub.ui.onboarding.mvi.OnboardingViewModel
import com.example.merchant_hub.ui.orders.mvi.OrdersViewModel
import com.example.merchant_hub.ui.saved.mvi.SavedOrdersViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { AppSettings() }
    single { createKSafe() }
    single { TokenStorage(get()) }
    single {
        HttpClientFactory.create(
            tokenStorage = get(),
            onRefreshSession = { get<AuthRepository>().refreshSession().isSuccess }
        )
    }
    single {
        AuthApiService(
            httpClient = get(),
            refreshClient = HttpClientFactory.createRefreshClient()
        )
    }
    single { LiveMerchantApiService(get()) }
    single { getRoomDatabase(getDatabaseBuilder()) }
    single { get<MerchantDatabase>().savedOrderDao() }
    single { get<MerchantDatabase>().savedOrderDeliveryDao() }
    single { get<MerchantDatabase>().savedOrderItemDao() }
    single<OnboardingRepository> { OnboardingRepositoryImpl(get()) }
    single<AuthRepository> { AuthRepositoryImpl(get(), get()) }
    single<MerchantRepository> { MerchantRepositoryImpl(get(), get()) }
    single<SavedOrdersRepository> { SavedOrdersRepositoryImpl(get(), get(), get()) }
    factory { CompleteOnboardingUseCase(get()) }
    factory { IsOnboardingCompletedUseCase(get()) }
    factory { ResetOnboardingUseCase(get()) }
    factory { LoginUseCase(get()) }
    factory { RegisterUseCase(get()) }
    factory { LogoutUseCase(get()) }
    factory { IsUserAuthenticatedUseCase(get()) }
    factory { ObserveAuthStateUseCase(get()) }
    factory { GetOrdersPageUseCase(get()) }
    factory { GetOrderDetailsUseCase(get()) }
    factory { UpdateOrderStatusUseCase(get()) }
    factory { GetDashboardSummaryUseCase(get()) }
    factory { GetCustomersPageUseCase(get()) }
    factory { CreateCustomerUseCase(get()) }
    factory { GetCatalogProductsUseCase(get()) }
    factory { CreateOrderUseCase(get()) }
    factory { ObserveSavedOrdersUseCase(get()) }
    factory { ObserveSavedOrderIdsUseCase(get()) }
    factory { ToggleSaveOrderUseCase(get()) }
    factory { UpsertSavedOrderUseCase(get()) }
    factory { RemoveSavedOrderUseCase(get()) }
    viewModel { OnboardingViewModel(get()) }
    viewModel { AuthViewModel(get(), get()) }
    viewModel { HomeViewModel(get(), get(), get()) }
    viewModel { DashboardViewModel(get(), get()) }
    viewModel { OrdersViewModel(get(), get(), get(), get(), get(), get()) }
    viewModel { SavedOrdersViewModel(get(), get(), get(), get()) }
    viewModel { CustomersViewModel(get(), get()) }
    viewModel { NewOrderViewModel(get(), get(), get(), get()) }
}
