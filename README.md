# Currency Exchange

A minimalist Android currency converter built with Jetpack Compose and Clean Architecture.

Real-time exchange rates powered by [apilayer](https://apilayer.com/marketplace/exchangerates_data-api) API with automatic conversion as you type.

<p align="center">
  <img src="assets/screenshot.png" width="300" alt="Currency Exchange screenshot" />
</p>

## Features

- Real-time currency conversion with debounced input (500ms)
- 170+ currencies loaded dynamically from API
- Offline fallback with cached rates
- Light/Dark theme with fintech color palette
- Splash screen with adaptive icon
- Portrait-only, auto-focused amount input

## Architecture

```
model/       Data classes (Currency)
data/        API interface, DTOs, Repository (caching, fallback)
domain/      Use cases (ConvertCurrency, GetSymbols)
di/          Hilt modules (Network, Repository)
ui/          ViewModel, Compose screen, Theme
```

MVVM + Clean Architecture with unidirectional data flow:

`UI -> ViewModel -> UseCase -> Repository -> API`

## Tech Stack

| Layer | Technology |
|---|---|
| UI | Jetpack Compose, Material 3 |
| State | StateFlow, combine + debounce + flatMapLatest |
| DI | Hilt |
| Network | Retrofit + OkHttp + Gson |
| Async | Kotlin Coroutines |
| Build | AGP 9.0, Kotlin 2.3, Version Catalog |

## Setup

1. Get a free API key at [apilayer.com](https://apilayer.com/marketplace/exchangerates_data-api)

2. Add your key to `local.properties`:

```properties
EXCHANGE_API_KEY=your_api_key_here
```

3. Build and run:

```bash
./gradlew assembleDebug
```

**Requirements:** Android Studio, JDK 11+, Min SDK 24

## Project Structure

```
app/src/main/java/com/example/testfintech/
├── App.kt                          # Hilt application
├── MainActivity.kt                 # Single activity host
├── model/
│   └── Currency.kt                 # Currency data class + fallbacks
├── data/
│   ├── ExchangeRateApi.kt          # Retrofit API interface
│   ├── ExchangeRateRepository.kt   # Repository interface
│   ├── ExchangeRateRepositoryImpl.kt # Caching + fallback logic
│   ├── RatesResponse.kt            # API response DTO
│   └── SymbolsResponse.kt          # API response DTO
├── domain/
│   ├── ConvertCurrencyUseCase.kt   # Conversion business logic
│   └── GetSymbolsUseCase.kt        # Symbols retrieval
├── di/
│   ├── NetworkModule.kt            # OkHttp, Retrofit, API providers
│   └── RepositoryModule.kt         # Repository binding
└── ui/
    ├── ConverterViewModel.kt       # Reactive state management
    ├── ConverterScreen.kt          # Compose UI components
    └── theme/
        ├── Color.kt
        ├── Theme.kt
        └── Type.kt
```
