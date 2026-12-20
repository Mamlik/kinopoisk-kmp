# Кадр

[![Build](https://github.com/Mamlik/kinopoisk-kmp/actions/workflows/check.yml/badge.svg)](https://github.com/Mamlik/kinopoisk-kmp/actions/workflows/check.yml)

Каталог фильмов на Kotlin Multiplatform и Compose Multiplatform для Android, Desktop и iOS. Есть две подборки, поиск, подробная карточка и избранное с доступом без сети. В шапке каталога кнопка RU/EN меняет язык интерфейса. Названия, жанры и описания приходят с сервера на языке источника.

Проект основан на [шаблоне курса](https://gitflic.ru/project/nkartyshov/mifi-kinopoisk-app), коммит `4b43b17`. Данные загружает [Kinopoisk API Unofficial](https://kinopoiskapiunofficial.tech/documentation/api/).

## Быстрый запуск

Нужны JDK 21 и доступ к репозиториям Gradle, Google и Maven Central для первой сборки. Gradle Wrapper входит в проект. Для Android установите SDK Platform 37.0 и Build Tools 36.0.0. Android Studio настраивает путь к SDK при открытии проекта, для командной строки можно использовать `ANDROID_HOME`.

```sh
git clone https://github.com/Mamlik/kinopoisk-kmp.git
cd kinopoisk-kmp
./gradlew :desktopApp:run
```

| Задача | Команда |
| --- | --- |
| Android APK | `./gradlew :androidApp:assembleDebug` |
| Установка на подключённое устройство | `./gradlew :androidApp:installDebug` |
| Сборка Desktop | `./gradlew :desktopApp:assemble` |
| Тесты на JVM | `./gradlew jvmTest` |

Для Windows используйте `gradlew.bat`. Готовый APK лежит в `androidApp/build/outputs/apk/debug/`. Сборка без персонального ключа также доступна в разделе Artifacts проверок [GitHub Actions](https://github.com/Mamlik/kinopoisk-kmp/actions).

### Подключение Кинопоиска

Сразу после клонирования доступен демокаталог из 16 фильмов по 8 на странице. Режим явно отмечен в интерфейсе. В нём можно проверить навигацию, поиск, обе пагинации и сохранение в настоящую базу Room.

Для загрузки актуальных подборок откройте [профиль API](https://kinopoiskapiunofficial.tech/profile). Скопируйте значение API-KEY в файл `kinopoisk.key` в корне проекта одной строкой, без кавычек, затем пересоберите приложение. Файл исключён из Git. Есть ещё два способа передать тот же ключ. Gradle проверяет источники в таком порядке:

1. Свойство Gradle `KINOPOISK_API_KEY` из пользовательского `~/.gradle/gradle.properties`.
2. Переменная окружения `KINOPOISK_API_KEY`.
3. Файл `kinopoisk.key`.

Задача `:shared:generateApiConfig` создаёт конфигурацию в каталоге сборки. Ключ входит в скомпилированный клиент. Не публикуйте APK или другие бинарные файлы, собранные с личным ключом. Публичный CI собирает деморежим.

Ktor запрашивает `/api/v2.2/films/collections` с номером страницы и типом подборки. Поиск использует `/api/v2.2/films`, карточка — `/api/v2.2/films/{id}`. В ленте загружается до 20 фильмов за запрос. При неверном ключе, превышении лимита или сбое сети приложение показывает ошибку и позволяет повторить запрос.

### iOS

На Mac с Xcode 26 и JDK 21 откройте `iosApp/iosApp.xcodeproj`, выберите схему `iosApp` и симулятор на Apple Silicon. Для физического устройства укажите свою команду подписи. SwiftUI встраивает Compose через `MainViewController`. Фаза Compile Kotlin Framework вызывает `:shared:embedAndSignAppleFrameworkForXcode` и подключает статический Shared.framework. Настроены `iosArm64` и `iosSimulatorArm64`.

```sh
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -configuration Debug \
  -destination 'generic/platform=iOS Simulator' -derivedDataPath build/ios \
  CODE_SIGNING_ALLOWED=NO build
```

## Архитектура

| Модуль | Назначение |
| --- | --- |
| `core/domain` | Модели, контракты источников и репозитория, четыре сценария использования |
| `core/network` | Ktor, сериализация JSON, обработка ответов и отдельный демокаталог |
| `core/db` | Room, SQLite, DAO, схема и платформенные пути к файлу БД |
| `core/ui` | Общие компоненты MovieGrid, MovieCard, Poster, PageHeader, тема и Compose Resources EN/RU |
| `features/main` | Каталог, подборки и поиск с отменой устаревших запросов |
| `features/detail` | Просмотр по ID и изменение избранного |
| `features/favorites` | Наблюдение за изменениями Room и постраничное чтение |
| `shared` | Реализация репозитория, сборка зависимостей, Nav3 и точки входа |
| `androidApp`, `desktopApp`, `iosApp` | Платформенные оболочки |

Поток данных проходит через `MovieRepository → UseCase → ViewModel → StateFlow → Screen`. Корневой компонент собирает состояние и передаёт экрану данные и обработчики событий. В Nav3 три маршрута — Home, Saved и Film(id). Для каждого элемента стека создаётся собственная ViewModel.

В узком окне каталог занимает две колонки, на широком экране помещается до семи. При ширине от 720 dp детали переходят в две колонки с постером слева. Обе ленты подгружают следующую страницу по кнопке «Показать ещё».

## Проверка без сети

1. Откройте фильм, добавьте его в избранное и закройте приложение.
2. Отключите сеть и запустите приложение заново. Кнопка «Избранное» доступна и при ошибке загрузки каталога.
3. Откройте сохранённую карточку. Данные берутся из Room до любого запроса деталей по сети. Для постеров используется кэш Coil. При отсутствии изображения появится заглушка.
4. Удалите фильм и снова добавьте его, оставаясь в карточке. Изменения записываются локально. Если сеть пропала после загрузки списка, можно сохранить и доступные данные из списка.
5. Сохраните больше 10 фильмов. Запрос к Room читает 10 записей и одну дополнительную для определения наличия следующей страницы. Порядок задаётся автоинкрементным ключом, новые фильмы идут первыми.

Тесты проверяют заголовок и параметры Ktor, ошибки API, повторное открытие Room, разбиение 23 записей на страницы, сохранение без сети и обе кнопки пагинации. Compose-тесты проходят весь маршрут с переключением языка в окнах 390 и 1100 dp. В CI отдельный сценарий на чистом Android-эмуляторе проверяет избранное после остановки процесса и отключения сети.
