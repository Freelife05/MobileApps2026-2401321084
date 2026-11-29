# 📚 BookCatalog

Личен каталог на книги за Android. Добавяш книга по ISBN номер, приложението само попълва данните ѝ от **Open Library**, а ти следиш какво искаш да прочетеш, какво четеш и какво вече си прочел.

| | |
|---|---|
| **Дисциплина** | Мобилни приложения |
| **Студент** | Стилян Милев, ФН 2401321084 |
| **APK** | [`apk/app-release.apk`](apk/app-release.apk) |

---

## 💡 Идея

Хората, които четат много, бързо губят представа кои книги имат, кои са прочели и кои са искали да прочетат. Ръчното записване е бавно и скучно.

**BookCatalog** решава това с бърз личен каталог: достатъчно е да въведеш ISBN номера от гърба на книгата и приложението взема заглавието, автора, издателя, годината и броя страници от интернет. Всяка книга има статус (**искам да прочета / чета / прочетена**) и бележка. Каталогът се пази на телефона и работи и без интернет.

## ⚙️ Как работи

При старт се показва списъкът „My books“, зареден от локалната Room база. Списъкът се обновява сам при всяка промяна, защото DAO-то връща `Flow`, който ViewModel-ът превръща в `LiveData`.

Бутонът **+** отваря формата. Потребителят въвежда ISBN и натиска 🔍. Приложението проверява контролната цифра на номера и изпраща REST заявка към Open Library чрез Retrofit. Отговорът (JSON) се превръща в `Book` и попълва полетата. Ако книгата не е намерена или няма интернет, под полето излиза съобщение.

При **Save** формата се валидира (заглавието е задължително, страниците трябва да са положително число) и книгата се записва в базата. Натискане на книга отваря редакцията. Изтриване става със swipe (с бутон **Undo**) или с кошчето и диалог за потвърждение. Данните остават след рестарт.

Иконката ◐ в горната лента сменя темата (светла, тъмна или като телефона). Изборът се пази в SharedPreferences.

## 🏗️ Архитектура

Приложението следва **MVVM** с **Repository** слой и ръчен **Dependency Injection**.

```
 ┌──────────────── UI ────────────────┐
 │ MainActivity (Toolbar + NavHost)   │
 │ BookListFragment   BookDetailFragment
 └──────────┬──────────────┬──────────┘
            │ observe LiveData
 ┌──────────▼──────────────▼──────────┐
 │ BookListViewModel  BookDetailViewModel
 └──────────────────┬─────────────────┘
                    │ suspend / Flow
           ┌────────▼────────┐
           │  BookRepository │  ← единствен източник на данни
           └───┬─────────┬───┘
               │         │
     ┌─────────▼──┐   ┌──▼──────────────┐
     │ Room       │   │ Retrofit        │
     │ BookDao    │   │ OpenLibraryApi  │
     │ (SQLite)   │   │ (REST / JSON)   │
     └────────────┘   └─────────────────┘
```

- **View** (Fragments) само показва данни и препраща действията на потребителя.
- **ViewModel** държи състоянието на екрана, оцелява при завъртане и съдържа логиката (валидация, търсене по ISBN).
- **Repository** обединява двата източника (Room и Open Library), така че екраните не знаят откъде идват данните.
- **AppContainer** създава базата, Retrofit клиента и Repository-то по веднъж (ръчен DI), а `BookCatalogApplication` го държи за цялото приложение.

| Пакет | Съдържание |
|---|---|
| `data/` | `Book` (Room entity), `ReadingStatus`, `BookDao`, `AppDatabase`, `BookRepository`, `Isbn`, `IsbnLookupResult` |
| `network/` | `OpenLibraryApi` (Retrofit), модели на JSON отговора и превръщането им в `Book` |
| `ui/list/` | `BookListFragment`, `BookListViewModel`, `BookAdapter` (RecyclerView + DiffUtil) |
| `ui/detail/` | `BookDetailFragment`, `BookDetailViewModel` (форма, валидация, ISBN търсене) |

### Технологии

| Технология | Версия | За какво |
|---|---|---|
| Kotlin | 2.2 | език |
| Android SDK | min 24, target 37 | платформа |
| Material Components (Material 3) | 1.10.0 | UI, светла/тъмна тема |
| Navigation Component | 2.9.0 | навигация между екраните |
| Room (+ KSP) | 2.8.5 | локална SQLite база |
| Lifecycle (ViewModel, LiveData) | 2.11.1 | MVVM |
| Kotlin Coroutines + Flow | 1.9.0 | асинхронна работа |
| Retrofit + Gson | 3.0.0 | REST заявки към Open Library |
| JUnit 4, kotlinx-coroutines-test, arch core-testing | | unit тестове |
| Espresso | 3.7.0 | UI тест |

## 🧭 Потребителски поток

```
 [My books] ──(+)──► [Add book] ──ISBN + 🔍──► полетата се попълват ──Save──► [My books]
     │                                                                          ▲
     ├──(натискане на книга)──► [Edit book] ──Save──────────────────────────────┤
     │                              └──🗑──► „Delete book?“ ──Delete────────────┤
     └──(swipe на книга)──► книгата изчезва ──Undo──► връща се ─────────────────┘
```

1. Отваряш приложението и виждаш списъка с книгите си (или „No books yet“).
2. Натискаш **+**, въвеждаш ISBN и натискаш 🔍. Данните се попълват.
3. Избираш статус, по желание пишеш бележка и натискаш **Save**.
4. За промяна натискаш книгата, редактираш и натискаш **Save**.
5. За изтриване плъзгаш книгата встрани (с **Undo**) или натискаш кошчето в редакцията.
6. За смяна на темата натискаш ◐ в списъка и избираш **Same as phone**, **Light** или **Dark**.

## ▶️ Стъпки за стартиране

**Готов APK**
1. Изтегли [`apk/app-release.apk`](apk/app-release.apk) на Android телефон (Android 7.0+).
2. Разреши „Инсталиране от неизвестни източници“ и отвори файла.

**От изходния код**
1. Инсталирай [Android Studio](https://developer.android.com/studio) (последна стабилна версия).
2. Клонирай репото:
   ```bash
   git clone https://github.com/Freelife05/MobileApps2026-2401321084.git
   ```
3. Отвори папката в Android Studio и изчакай **Gradle Sync**.
4. Избери емулатор или свързан телефон и натисни **▶ Run**.

За търсенето по ISBN е нужен интернет. Всичко останало работи и офлайн.

**Примерни ISBN за проба:** `9780441172719` (Dune), `0451524934` (1984), `9780743273565` (The Great Gatsby), `9780141439518` (Pride and Prejudice).

## 🧪 Тестове

| Вид | Брой | Как се пуска |
|---|---|---|
| Unit тестове (JVM) | 51 | `./gradlew testDebugUnitTest` |
| Покритие на кода | 21 % от редовете | `./gradlew createDebugUnitTestCoverageReport` → `app/build/reports/coverage/test/debug/index.html` |
| UI тест (Espresso) | 2 | `./gradlew connectedDebugAndroidTest` (с пуснат емулатор) |

Unit тестовете проверяват валидацията на ISBN, превръщането на JSON отговора, Repository-то (CRUD и търсене, включително без интернет и при грешка на сървъра) и двата ViewModel-а. Използват фалшиви (fake) версии на базата и API-то, затова не им трябва устройство.

Espresso тестът `AddBookFlowTest` минава през основния сценарий: **+** → попълва заглавие и автор → **Save** → проверява, че книгата е в списъка. Проверява и грешката при празно заглавие.

## ✅ Качество на кода

| Проверка | Команда | Резултат |
|---|---|---|
| **ktlint** 1.8.0 (стил на Kotlin, `android_studio` стил от `.editorconfig`) | `./gradlew ktlintCheck` (автоматична поправка: `./gradlew ktlintFormat`) | 0 грешки |
| **detekt** 1.23.8 (сложност, „магически числа“, погълнати изключения…) | `./gradlew detekt` → `app/build/reports/detekt/detekt.html` | 0 проблема |
| **Memory leaks** | `_binding = null` в `onDestroyView()` на всеки Fragment, `observe(viewLifecycleOwner)`, ViewModel-ите не държат `Context` или `View` | предотвратени в кода |

Настройките на detekt са в `config/detekt/detekt.yml`.

## 🔑 Тестови акаунти

Не са нужни. Приложението няма регистрация и вход: данните се пазят локално на устройството, а Open Library не изисква API ключ.

## 📸 Скрийншотове

| Списък с книги | Добавяне по ISBN | Редакция |
|:---:|:---:|:---:|
| <img src="docs/images/01_book_list.png" width="230" alt="Списък с книги"> | <img src="docs/images/02_add_book_isbn_lookup.png" width="230" alt="Добавяне по ISBN"> | <img src="docs/images/03_edit_book.png" width="230" alt="Редакция"> |

| Изтриване с потвърждение | Swipe + Undo | Тъмна тема |
|:---:|:---:|:---:|
| <img src="docs/images/04_delete_dialog.png" width="230" alt="Диалог за изтриване"> | <img src="docs/images/05_swipe_delete_undo.png" width="230" alt="Swipe и Undo"> | <img src="docs/images/06_book_list_dark.png" width="230" alt="Тъмна тема"> |

| Смяна на темата |
|:---:|
| <img src="docs/images/07_theme_dialog.png" width="230" alt="Избор на тема"> |

## 📦 APK

Подписаният release APK е в [`apk/app-release.apk`](apk/app-release.apk).
