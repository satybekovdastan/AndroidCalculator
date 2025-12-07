# Loan Calculator (тестовый проект)

<p float="left">
  <img src="screenshots/light_screen.png" alt="Light theme" width="300"/>
  <img src="screenshots/dark_screen.png" alt="Dark theme" width="300"/>
</p>

## Кратко

- Экран расчета займа: ввод суммы, выбор срока, расчет итоговой суммы и даты возврата, отправка заявки.
- Архитектура презентации: UDF/Redux подход (ViewModel как Store, State, Action, Reducer).
- Бизнес-логика инкапсулирована в ViewModel (Store), который использует Repository для доступа к данным.
- DI: Koin для внедрения зависимостей.
- Тесты: JUnit + MockK + Kotlin Coroutines Test, покрывают ключевые сценарии ViewModel и логику состояний.

## Стек

- Kotlin 1.9+, Jetpack Compose
- Kotlin Coroutines: async/await, Flow
- DI: Koin
- Архитектура: UDF/Redux (State, Action, Reducer) + Repository
- Сеть: Retrofit + OkHttp
- Тестирование: JUnit, MockK, kotlinx-coroutines-test

## Структура (ключевое)

Проект разделен на следующие Gradle-модули:

### app (модуль приложения)
- Собирает все feature и core модули в финальное приложение.
- Отвечает за навигацию верхнего уровня между фичами.
- Инициализирует DI-контейнер Koin в классе `MyApplication`.
- **MainActivity.kt**: Точка входа, настройка системных UI (статус-бар, навигация).
- **Navigation**: Compose Navigation для роутинга между экранами.
- **Theme**: Глобальная тема приложения (Material 3), поддержка светлой/темной темы.

### feature:loan (модуль фичи "Калькулятор займа")
Содержит всю логику и UI, связанные с экраном калькулятора:

- **LoanViewModel.kt**: Выступает в роли Store. Хранит `StateFlow<LoanState>`, обрабатывает Action, управляет сайд-эффектами и делегирует изменения состояния в Reducer.
- **LoanStore.kt**: Инкапсулирует Redux-логику: хранит состояние, применяет Reducer, обрабатывает асинхронные эффекты через coroutines.
- **LoanReducer.kt**: Чистая функция `(LoanState, LoanAction) -> LoanState`, применяет синхронные мутации к состоянию.
- **LoanCalculatorContract.kt**: Контракт экрана, включающий:
  - **LoanState.kt**: Состояние (`amount`, `durationDays`, `isLoading`, `error`, `successMessage`, `selectedTheme`). Computed properties: `totalRepay`, `dueDate`, `isValid`.
  - **LoanAction.kt**: Все возможные действия (`ChangeAmount`, `ChangeDuration`, `ApplyLoan`, `DismissError`, `DismissSuccess`, `ChangeTheme`).
  - **LoanEffect.kt**: Одноразовые "команды" для UI (например, `ShowToast`).
- **LoanScreen.kt**: Composable UI экрана калькулятора.
- **views/**: Переиспользуемые UI-компоненты:
  - `InputSection.kt`: Слайдеры для ввода суммы и срока.
  - `ResultRow.kt`: Строки результатов с иконками.
  - `ThemeSwitcher.kt`: Переключатель темы (System/Light/Dark).
- **di/featureModule.kt**: DI-модуль Koin для регистрации `LoanViewModel` и других зависимостей фичи.

### core:network (модуль сетевого слоя)
Содержит абстракции и реализации для работы с сетью:

- **Retrofit интерфейсы**: API эндпоинты для отправки заявки на займ.
- **OkHttp клиент**: Конфигурация, интерсепторы для логирования, авторизации.
- **Сетевые DTO**: Data Transfer Objects для запросов/ответов API.
- **LoanRepositoryImpl (network)**: Реализация сетевой части `ILoanRepository` (`sendApply()`).
- **di/networkModule.kt**: Регистрация Retrofit, OkHttp, сетевых зависимостей.

### core:cache (модуль кэширования и хранения данных)
Отвечает за сохранение и загрузку данных на устройстве:

- **SharedPreferences/DataStore**: Сохранение пользовательских настроек (сумма, срок, тема).
- **LoanRepositoryImpl (cache)**: Реализация части `ILoanRepository`, отвечающей за кэширование (`loadSavedAmount()`, `saveAmount()`, `loadTheme()`, `saveTheme()`).
- **di/cacheModule.kt**: Регистрация SharedPreferences/DataStore провайдеров.

### core:data (модуль доменных моделей и контрактов)
- **ILoanRepository.kt**: Контракт репозитория (интерфейс):
  - `suspend fun sendApply(amount: Float, days: Int): Result<Unit>`
  - `suspend fun loadSavedAmount(): Float?`
  - `suspend fun saveAmount(value: Float)`
  - `suspend fun loadTheme(): AppTheme`
  - `suspend fun saveTheme(theme: AppTheme)`
- **Domain Models**: Доменные модели данных, независимые от слоя презентации.

### feature:loan:test (модуль тестов)
- **LoanViewModelTest.kt**: Юнит-тесты на ViewModel (Store):
  - Инициализация из сохраненных данных.
  - Изменение суммы/срока и пересчет `totalRepay`.
  - Успешная/неуспешная отправка заявки.
  - Управление состояниями загрузки и ошибок.
- **LoanReducerTest.kt**: Тесты чистого Reducer (изоляция логики изменения состояния).
- **MainDispatcherRule.kt**: JUnit правило для подмены Main Dispatcher в тестах корутин.
- **Моки**: MockK (`mockk<ILoanRepository>()`) для изоляции внешних зависимостей.
- **Coroutines Testing**: `runTest`, `advanceUntilIdle`, `TestDispatcher` для управления временем в тестах.

## Как это работает (коротко)

- **ViewModel (Store)** хранит `StateFlow<LoanState>`.
- **UI (Composable функция)** вызывает `viewModel.dispatch(Action)`.
- **ViewModel.dispatch()**:
  - Для асинхронных операций (`.ApplyLoan`) запускает `viewModelScope.launch{}`.
  - Внутри корутины сначала отправляется экшен для показа загрузки (`dispatch(ShowLoading)`).
  - Выполняется `repository.sendApply()`.
  - По результату рекурсивно вызывается `dispatch()` с экшеном `.ApplyLoanSuccess` или `.ApplyLoanFailure`.
  - Для синхронных Action (`.ChangeAmount`, `.ChangeDuration`) вызывается редьюсер, который возвращает новый State, после чего `_state.value` обновляется.

### Вычисляемые значения для UI

- Реализованы как `val` внутри `data class LoanState`.
- Ставка: `15%`.
- `totalRepay = amount + amount * 0.15`.
- `dueDate = LocalDate.now().plusDays(durationDays)`.

## Установка и запуск

1. **Требования**
   - Android Studio (последняя версия).
   - JDK 17+.

2. **Клонирование**
   - `git clone <repo_url>`
   - Откройте проект в Android Studio.

3. **Зависимости**
   - Gradle автоматически скачает все необходимые зависимости при первой синхронизации проекта.

4. **Сборка и запуск**
   - Выберите конфигурацию запуска `app` и соберите проект (Build > Make Project).
   - Запустите на эмуляторе или физическом устройстве (`Shift+F10`).

## Тесты

- Запустить тесты можно через Android Studio (`Run 'Tests in ...'`) или из командной строки Gradle: `./gradlew test`.
- Используется JUnit + MockK + Coroutines Test:
  - Проверяется инициализация ViewModel из сохраненных данных (`init loads saved data from repository`).
  - Сохранение данных при изменении суммы/срока.
  - Корректный расчет `totalRepay` (`ChangeAmount recalculates Total Repayment automatically`).
  - Успешная и неуспешная отправка заявки (`ApplyLoan success flow` / `ApplyLoan error flow`).
- Моки создаются с помощью `mockk<ILoanRepository>()`. Асинхронные вызовы мокаются через `coEvery { ... } returns ...`.

## DI в реальном приложении

- В классе `MyApplication` инициализируется Koin (`startKoin`).
- Определяются модули (`networkModule`, `repositoryModule`, `featureModule`).
- Koin автоматически создает и предоставляет зависимости (ViewModel, Repository). ViewModel инжектируется в Composable функции с помощью `koinViewModel()`.

## Заметки

- Reducer — чистая функция, изменяет состояние предсказуемо.
- Асинхронные эффекты обрабатываются в ViewModel через coroutines.
- Repository паттерн обеспечивает тестируемость и разделение слоев.
