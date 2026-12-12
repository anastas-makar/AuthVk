# AuthVk

Авторизация через VK ID с обменом токена в отдельной ключнице. Ключница возвращает:

```json
{
  "sessionId": "s....",
  "sessionSecret": "...",
  "personalEncryptionKey": "...",
  "personalEncryptionKeyVersion": 1,
  "name": "Анна"
}
```

`AuthVk` передаёт персональный ключ в `PersonalCrypto`, не публикуя его через
`AuthInterface`. Сессия считается успешно сохранённой только после сохранения
ключа. Выход подтверждается диалогом. Для удаления аккаунта компонент повторно
авторизуется через VK ID, отправляет свежий токен в ключницу, затем завершает
текущую Auth-сессию и очищает локальные данные. Если запрос удаления не прошёл,
пользователь остаётся авторизованным и может повторить попытку.

Чтобы показать опцию удаления в строке приветствия, передайте обработчик:

```kotlin
VkWelcomeRow(
    name = auth.getName(),
    onLogout = { vm.logout() },
    onDeleteAccount = { vm.deleteAccount() }
)
```

Удаление помечает аккаунт в ключнице и не удаляет сам VK ID. Перед этим ключница
вызывает подписанный внутренний endpoint Auth, который отзывает все сессии с тем
же `userId`; обычный logout отзывает только текущую сессию.

## Настройка адресов

AuthVk не читает `local.properties` и не вшивает адреса в AAR. Корневое приложение читает свои настройки и передаёт их через `AuthVkConfig`:

```kotlin
val authVkConfig = AuthVkConfig(
    keyServiceBaseUrl = BuildConfig.KEY_SERVICE_BASE_URL,
    authApiBaseUrl = BuildConfig.AUTH_API_BASE_URL
)
val authApi = AuthApiProvider.api(auth, authVkConfig)
```

Оба адреса должны использовать HTTPS и заканчиваться `/`. `keyServiceBaseUrl` задаёт базу для запросов входа и удаления (`auth/vk` и `auth/vk/delete`), `authApiBaseUrl` — для подписанного logout (`auth/logout`). Настройки принадлежат приложению, поэтому один AAR можно подключать в разные приложения с разными адресами.

Запрос входа уходит в ключницу, а подписанный logout — непосредственно в Auth. Тело и заголовки ответа ключницы не записываются в HTTP-лог.

## Создание ViewModel

```kotlin
val vm: VkAuthViewModel = viewModel(
    factory = VkAuthViewModelFactory(
        context = app.applicationContext,
        auth = app.auth,
        personalCrypto = app.personalCrypto,
        api = app.authApi,
        diagnostics = app.diagnostics
    )
)
```

`app.personalCrypto` создаётся в composition root приложения:

```kotlin
val personalCrypto: PersonalCrypto = AndroidPersonalCrypto(applicationContext)
```

Сначала нужно опубликовать `pro.progr:personal-crypto:0.0.1-alpha` и
`pro.progr:diagnostics:0.1.0-alpha`, затем собирать и публиковать
`pro.progr:auth-vk:1.3.0-alpha`.

`Diagnostics` передаётся снаружи, чтобы приложение само выбирало приёмник
диагностики. AuthVk добавляет безопасные breadcrumbs по этапам авторизации,
сообщает о неожиданных ошибках входа, проблемах с Keystore и восстановлении
зашифрованного секрета. Токены, ключи, идентификаторы пользователя и содержимое
ответов в события не записываются. Отмена входа и сетевые ошибки при logout не
отправляются как non-fatal. Ошибки сети во время явно запрошенного пользователем
входа отправляются как non-fatal, чтобы их можно было увидеть без ожидания
следующего сбоя.

Правила резервного копирования окончательно задаёт основное приложение. Оно
должно исключить `auth.prefs.xml`, `tink_prefs.xml`,
`personal_crypto.prefs.xml` и `personal_crypto_tink_prefs.xml`.


### Runtime API configuration

This library does not embed service URLs in its AAR. The host application must provide its endpoint configuration through `AuthVkConfig`, `OwlGameConfig`, or `TodosConfig` at composition-root construction time. Each URL must use HTTPS and end with `/`. CI publishes the release artifact to GitHub Packages; repository credentials are supplied through `GITHUB_USERNAME` and `GITHUB_TOKEN`.
