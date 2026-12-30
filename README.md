# 🎄 Christmas Tree Generator (Christmas Studio)

**Christmas Coding Challenge — Day 17**

<p align="center">
  <img src="docs/screenshots/banner.png" alt="Christmas Tree Generator showcase banner" width="100%" />
</p>

Интерактивное оффлайн-приложение для Android на **Kotlin + Jetpack Compose**, которое процедурно генерирует уникальные рождественские ёлки на Compose `Canvas`. Вместо готовых картинок каждая ёлка рисуется динамически по детерминированному `seed` и выбранным параметрам формы, веток, украшений, гирлянд, палитры и снегопада.

<p align="center">
  <img src="app/src/main/res/drawable/studio_avatar.jpg" alt="Christmas Studio icon" width="120" />
</p>

---

## 📱 Скриншоты

| Studio | Customize | My Trees | Settings |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/studio.png" alt="Studio Screen" width="210" /> | <img src="docs/screenshots/customize.png" alt="Customize Your Tree Screen" width="210" /> | <img src="docs/screenshots/my-trees.png" alt="My Trees Gallery Screen" width="210" /> | <img src="docs/screenshots/settings.png" alt="Studio Settings Screen" width="210" /> |

---

## ✨ Возможности

- **Процедурная генерация по seed**: одинаковый `seed` и параметры всегда дают идентичную ёлку.
- **Случайная генерация**: кнопка **Generate New Tree** (и тап по холсту) с режимом **Keep Style & Palette**.
- **Гибкая кастомизация (6 вкладок)**:
  - **Shape**: высота (`Small` / `Medium` / `Large`), ширина (`Slim` / `Balanced` / `Wide`), густота (`Sparse` / `Medium` / `Dense`), длина веток (`Short` / `Medium` / `Long`) и симметрия (`Regular` / `Organic`).
  - **Style**: `Classic Fir`, `Nordic Pine` (многоярусная скандинавская ель с плавными изогнутыми лапами и тонкими хвоинками на кончиках), `Snowy Tree` и `Fantasy Tree` (с золотыми гирляндами).
  - **Ornaments**: количество (`0–48`), размер (`0.6x–1.5x`), распределение (`Balanced` / `Crown` / `Cascade`) и 6 типов игрушек (`Christmas Balls`, `Golden Stars`, `Small Bells`, `Snowflakes`, `Candy Canes`, `Tiny Gifts`).
  - **Palette**: 5 праздничных палитр (`Classic Christmas`, `Nordic Winter`, `Golden Christmas`, `Candy Christmas`, `Frozen Christmas`).
  - **Lights**: включение, плотность, яркость, палитра (`Warm Gold` / `Festive` / `Frost`) и мерцание.
  - **Snow**: снег на ветках, падающий снег и его интенсивность (`Low` / `Medium` / `High`).
- **Масштабирование в кастомизации**: жест щипка (pinch-to-zoom `1.0x–3.0x`), перетаскивание, двойной тап и компактные кнопки `- / 1.0x / +`.
- **Галерея «My Trees»**: сохранение избранных ёлок (до 24 записей), быстрый просмотр, повторное открытие, редактирование, шаринг и удаление.
- **Studio Preview & Export**: чистый полноэкранный предпросмотр с бейджем `#seed`, переключением снега, сохранением PNG (`1080×1350`) в галерею (`MediaStore`) и системным шарингом через `FileProvider`.
- **Настройки**: управление анимациями (мерцание гирлянд, снегопад, `Reduce All Motion`), статистика оффлайн-хранилища и очистка сохранённых деревьев.
- **100% оффлайн**: без интернета, регистрации и сторонних API.

---

## 🎨 Дизайн-система

| Токен | Цвет | Назначение |
| :--- | :--- | :--- |
| `DarkForest` | `#102F29` | Основной фон |
| `DeepEvergreen` | `#173F35` | Карточки, холст, нижняя навигация |
| `WarmCream` | `#FFF8EC` | Светлые панели настроек и текст |
| `ChampagneGold` | `#D8B978` | Основные акценты и кнопки действий |
| `MutedBurgundy` | `#99443A` | Опасные действия и праздничные акценты |
| `OnSurfaceMuted` | `#A6CFC1` | Вторичный текст |

Кастомная тема Material 3 с сочетанием `FontFamily.Serif` для заголовков и `FontFamily.SansSerif` / `Monospace` для контролов и `seed`.

---

## 🏗 Архитектура

Проект построен по схеме **MVVM** с разделением на слои:

```text
app/src/main/java/com/nadinee/christmastree/
├── MainActivity.kt
├── data/
│   ├── export/TreeImageExporter.kt      # Рендер PNG 1080×1350, MediaStore и FileProvider
│   ├── local/StudioDataStore.kt         # DataStore Preferences + kotlinx.serialization
│   └── repository/
│       ├── TreeRepository.kt
│       └── TreeRepositoryImpl.kt
├── domain/
│   ├── generator/
│   │   ├── DeterministicRng.kt          # Воспроизводимый генератор случайных чисел
│   │   └── TreeGeometryGenerator.kt     # Расчёт геометрии ярусов, хвои, игрушек и гирлянд
│   ├── model/TreeConfig.kt              # Модели, палитры, стили, настройки и санитизация
│   └── usecase/GenerateRandomTreeUseCase.kt
├── graphics/
│   └── TreeCanvas.kt                    # Отрисовка на Compose Canvas + анимации 60fps
└── presentation/
    ├── components/StudioComponents.kt   # Нижняя навигация, segmented control, слайдеры, тоглы
    ├── screens/
    │   ├── StudioScreen.kt
    │   ├── CustomizeScreen.kt
    │   ├── SavedTreesScreen.kt
    │   ├── PreviewShareScreen.kt
    │   └── SettingsScreen.kt
    ├── theme/{Color,Theme,Type}.kt
    └── viewmodel/StudioViewModel.kt     # StateFlow с мгновенным обновлением UI
```

### Производительность
- Статическая геометрия дерева пересчитывается **только** при изменении `TreeConfig`, размера холста или режима `compact`.
- Анимация мерцания гирлянд, свечения звезды и падающего снега работает через `withFrameNanos` без пересборки родительского дерева композиции.
- При экспорте в PNG используется тот же `TreeGeometryGenerator`, что и на живом экране — изображение на выходе полностью совпадает с предпросмотром.

---

## 🛠 Стек и требования

- **Язык**: Kotlin `2.0.21` (K2)
- **UI**: Jetpack Compose (BOM `2025.02.00`), Material 3, Navigation Compose `2.8.9`
- **Графика**: Compose `Canvas` + Android `Canvas` / `Bitmap` для экспорта
- **Хранение**: DataStore Preferences `1.1.4` + `kotlinx-serialization-json` `1.7.3`
- **Сборка**: AGP `8.13.2`, Gradle `8.13`, Java `11`
- **SDK**: `minSdk = 24`, `targetSdk = 36`, `compileSdk = 36`
- **Тесты**: JUnit `4.13.2`, `kotlinx-coroutines-test` `1.9.0`

---

## 🚀 Запуск и сборка

1. Откройте папку проекта в **Android Studio** (Narwhal 3 / 2025.1.3 или новее).
2. Дождитесь завершения **Gradle Sync** (при необходимости нажмите **Sync Project with Gradle Files**).
3. Выберите эмулятор или устройство (Android 7.0+, API 24+) и нажмите **Run**.

Сборка и запуск unit-тестов из терминала:

```bash
# Сборка debug APK
./gradlew :app:assembleDebug

# Запуск unit-тестов генератора и сериализации
./gradlew :app:testDebugUnitTest
```

---

## 🧪 Unit-тесты

- `TreeGeometryGeneratorTest` — проверяет детерминированность по `seed`, различие раскладки при разных сидах, соблюдение плотности веток, высоты и ширины, нахождение игрушек в границах кроны и безопасную санитизацию некорректных значений.
- `GenerateRandomTreeUseCaseTest` — проверяет режим `keepStyleAndPalette` и round-trip сериализацию `TreeConfig` через `kotlinx.serialization`.
