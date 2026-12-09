# VITAL — глубокий технический и продуктовый аудит

Дата: 2026-12-09  
Проверенная ветка: `main`  
Тип проверки: статический аудит исходников, структуры проекта, UX-потоков, хранения данных и AI-интеграции.

> Важно: это не результат Android-сборки и не инструментального тестирования на устройстве. В репозитории нет GitHub Actions workflow и автоматических status checks; CodeAssist-проект не содержит Gradle wrapper. Поэтому компиляция после последних правок здесь не подтверждена.

## Краткий вывод

VITAL уже является работающим MVP: навигация, AI-чат, локальные записи, базовые измерения, график одного числового ряда, сохранённые API-подключения и общий контекст диалога существуют в коде. Это больше не просто статический макет.

Но это пока **ранний персональный прототип**, а не надёжный медицинский дневник и не полноценная health-intelligence платформа. Самые большие риски сейчас не в отсутствии новых AI-функций, а в целостности и сохранности личных данных, качестве памяти, валидации записей и непроверенной сборке.

## Исправления, внесённые во время аудита

- Согласие на отправку переписки внешнему AI теперь хранится отдельно для каждого провайдера. Разрешение для одного сервиса не переносится автоматически на другой.
- Разрешение на передачу проверенных пользователем записей здоровья также разделено по провайдерам.
- Удаление API-ключа провайдера удаляет сохранённые профили этого провайдера и отзывает оба его разрешения.
- Распознавание команд записи защищено от ряда отрицательных формулировок вроде «не записывай».
- Ответ «да» для подтверждения записи теперь должен быть однозначным, а не произвольной фразой, начинающейся с «да».
- Кнопка нового чата сбрасывает незавершённое подтверждение сохранения.
- Диалог AI-настроек профиля получил прокрутку.
- Удаление отдельной медицинской записи теперь требует подтверждения.
- Уточнены подписи, которые раньше создавали впечатление, будто импорт документов и расширенная аналитика уже существуют.
- Категория самочувствия унифицирована в быстром добавлении.

Эти изменения отправлены в `main`, но не прошли Android build/test.

## Критические и высокоприоритетные проблемы

### P1 — целостность и сохранность данных

1. **Ошибки шифрования и расшифровки скрываются.** В `AiProvider.encrypt()` ошибка превращается в `null`, а `decrypt()` возвращает пустую строку. `HealthMemoryStore.load()` также превращает ошибки JSON в пустой список. При сбое Keystore, повреждении ciphertext или несовместимости формата приложение может показать пустую библиотеку, а следующая запись способна перезаписать прежнее содержимое. Это самый опасный дефект текущего хранения. Нужны строгие результаты операций, явное состояние «данные недоступны», запрет перезаписи при ошибке чтения, резервная копия до миграций и тесты восстановления.
2. **Ограничение библиотеки здоровья в 300 записей.** Старые записи отбрасываются молча. Для личной истории здоровья это плохое ограничение. До внедрения БД нельзя silently удалять историю; в целевой архитектуре нужен SQLite/Room-подобный репозиторий с миграциями и индексами.
3. **Нет автоматической проверки сборки.** В репозитории не обнаружены тесты и GitHub Actions workflows; на последнем commit нет status checks. Каждая крупная правка остаётся непроверенной до ручной сборки в CodeAssist. Нужен воспроизводимый локальный smoke-test-процесс, а затем доступный CI, совместимый с форматом проекта.
4. **Память чата имеет ограничение и риск смещения индексов.** История хранится максимум в 300 сообщений, а summary использует счётчик позиции в transcript. После обрезки первых сообщений этот счётчик может перестать соответствовать новой последовательности. Extractive summary также не является надёжной долговременной памятью: она выбирает первые предложения, не разрешает противоречия и может терять старые факты. Нужны устойчивые ID сообщений, версия/диапазон summary, явное управление retention и тесты длинных диалогов.
5. **Ввод медицинских записей недостаточно валидируется.** Дата — свободный текст; формат даты и числовые значения не проверяются. График сортирует даты строково, поэтому некорректная дата может нарушить хронологию. Нужна строгая дата, нормализация единиц и отдельные правила валидации по типу записи.

### P1 — AI и приватность

6. **Поддержка провайдеров заявлена шире, чем фактически реализована.** Все сервисы используют один путь `/models` и `/chat/completions`. Это не универсальный API. OpenCode Zen и модели/провайдеры с Responses, Anthropic Messages, нестандартной авторизацией или другим форматом могут не работать. Нужен реестр возможностей и отдельные адаптеры; несовместимые варианты следует помечать как экспериментальные или временно скрыть.
7. **Локальный парсер команд записи — только ограниченный набор регулярных выражений.** Он распознаёт несколько измерений и фраз о самочувствии, но не умеет надёжно извлекать произвольные анализы, лекарства, несколько показателей из одной фразы, даты и отношения между событиями. Регулярные выражения не должны быть единственным источником медицинской структуры. Нужны явная модель команды, разбор нескольких значений, предварительный просмотр и подтверждение каждого извлечённого поля.
8. **Подтверждение записи не является полноценным workflow для всех фраз.** Для поддерживаемых шаблонов есть локальное состояние ожидания ответа; для произвольных формулировок AI может спросить о сохранении, но у приложения нет универсального механизма продолжить этот запрос и сохранить разобранную структуру. Нужен единый pending-action state machine, а не зависимость от текста ответа модели.
9. **VITAL Brain пока тонкий фасад.** Он проверяет согласие и собирает контекст, но сетевой вызов, состояние чата, разбор команд и часть бизнес-логики остаются в `AiScreen`. Это не полноценный оркестратор, не агентная система и не команда моделей. Не стоит наращивать «мультиагентность», пока не отделены use cases, хранилища и политики безопасности.

### P2 — библиотека и аналитика здоровья

10. **Модель записи слишком плоская.** Один набор `title/value/unit/notes` используется для анализов, препаратов, питания, измерений и симптомов. Референсные диапазоны, дозировки, схема приёма, интенсивность симптомов, время, источник и временные связи лежат в свободном тексте. Нужны типизированные модели для лабораторных результатов, измерений, препаратов, симптомов и питания с сохранением общего timeline.
11. **Статус «проверено» может быть неверно понят.** Это отметка самого пользователя, а не проверка врачом или лабораторией. В интерфейсе теперь используется более точная подпись «ПРОВЕРЕНО ТОБОЙ»; в дальнейшем это следует закрепить отдельным полем provenance/verification status.
12. **Динамика ограничена одним числовым рядом.** Сейчас выбирается первый подходящий показатель, у которого есть две точки с совпадающими названием и единицей. Нет выбора метрики, диапазона дат, осей/подписей значений, нескольких графиков, референсных диапазонов или объяснения достаточности данных. Это честный MVP, но не полноценная аналитика.
13. **Нет поиска, сортировки и пакетного управления библиотекой.** Есть только фильтр категории и список записей. Нужны поиск, фильтры по периоду/типу/источнику, сортировка, безопасное удаление и экспорт/импорт.
14. **Экспорт пока делится JSON как текст через Android Sharesheet.** Это не полноценный файл экспорта и обратного импорта. Нужны реальный JSON-файл, версия схемы, проверка целостности и импорт с предварительным просмотром и разрешением конфликтов.
15. **Удаление медицинских записей не удаляет сведения из истории AI.** Сейчас интерфейс прямо сообщает, что чат и API-подключения остаются. Это допустимо, но нужен отдельный понятный экран управления всеми локальными данными: библиотека, чат, summary, подключения, разрешения.

### P2 — UX, доступность и архитектура

16. **Некоторые элементы интерфейса остаются слишком мелкими.** Встречаются подписи 8–10sp и кликабельные текстовые зоны с маленькой областью касания. Нужно привести основные touch targets к 48dp и проверить масштабирование шрифта.
17. **Контраст части вторичного текста недостаточен.** Приблизительный WCAG contrast ratio на фоне `#F3F1E9`: `#89928B` ≈ 2.84:1, `#547C70` ≈ 4.13:1, `#C47B61` ≈ 2.92:1, `#AE7540` ≈ 3.43:1, `#B65F5C` ≈ 3.88:1. Это недостаточно для обычного текста; особенно проблемны мелкие подписи и статусы. Палитру нужно затемнить и проверить на всех поверхностях.
18. **Много Unicode-символов вместо согласованных иконок.** Их форма и выравнивание зависят от шрифта и устройства. Нужен единый набор vector icons и semantics для всех интерактивных элементов.
19. **Нет автопрокрутки чата к новому сообщению и удобного retry.** При длинной переписке пользователь может не увидеть новый ответ; после сетевой ошибки нет отдельной кнопки повторить запрос.
20. **Новый чат очищается одним нажатием без подтверждения.** Это может удалить длинную важную переписку случайным тапом. Нужен диалог подтверждения и, возможно, архивирование диалогов.
21. **Настройки AI дублируются в AI-разделе и Профиле.** Два интерфейса повышают риск расхождения поведения. Лучше оставить один экран управления подключениями, а в профиле — ссылку на него.
22. **Список сохранённых подключений ограничен базовыми операциями.** Нет полноценного управления отдельными профилями: переименование, удаление одного профиля, проверка подключения, отметка текущего и понятное отображение ошибок ключа.
23. **В коде остались неиспользуемые элементы/заготовки**, включая демонстрационный граф `PreviewSignalGraph` и часть старых UI-компонентов. Их следует удалить после проверки ссылок, чтобы случайно не вернуть фиктивную аналитику.
24. **`DESIGN_REVIEW.md` устарел и противоречит текущему продукту.** Он описывает старый визуальный прототип как нерабочий, предлагает тёмную палитру и другую реализацию. Текущая согласованная основа — Mineral & Forest со светлой темой. Документ нужно пометить как исторический или заменить актуальной спецификацией.

### P3 — готовность продукта

25. Нет импорта PDF/фото и OCR медицинских документов.
26. Нет реальных напоминаний о лекарствах: отсутствуют расписания, повторения, часовой пояс, уведомления, разрешения и обработка перезагрузки устройства.
27. Нет интеграции Health Connect, носимых устройств или системных источников активности/сна.
28. Нет научного поиска и проверяемых источников в ответах AI.
29. Нет тёмной темы, переключения языка и региона. Сейчас это честно обозначено как не реализованное.
30. Package/namespace всё ещё `com.example.vital`; до релиза нужен постоянный application ID, версия, подпись и политика обновлений.
31. Нет опубликованной политики конфиденциальности, пользовательских условий и полного процесса подготовки к распространению. До публичного релиза нужно отдельно оценить требования рынка ЕС/СНГ и юридический статус медицинских функций.

## Что оставить, что отложить, что убрать

### Оставить и укреплять
- Пять основных разделов: Главная, AI, Здоровье, Данные, Профиль.
- Один общий диалог между моделями, но с честно ограниченным контекстом.
- Локальное хранение и отдельные согласия на передачу чата и медицинских записей.
- Ручной ввод, редактирование и удаление записей.
- Аналитику только по фактическим данным, без выдуманных score и образцовых графиков.

### Отложить
- Несколько AI-моделей, работающих как команда. Для первой надёжной версии это увеличит стоимость, задержку и сложность; достаточно одной основной модели и отдельной проверки только для чувствительных ответов.
- Проактивные медицинские рекомендации и самостоятельные выводы. Сначала нужны структурированные данные, источники, правила уверенности и безопасная система уведомлений.
- Сложные health scores, прогнозы и автоматические корреляции. Без достаточной истории они будут создавать ложную точность.

### Убрать или не добавлять
- Декоративные графики с вымышленными точками.
- Кнопки без рабочего действия.
- Повторяющиеся карточки и дублирующие настройки.
- Слова «анализ», «интеллект», «проверено» там, где функция пока только считает записи или пользователь сам поставил отметку.

## Рекомендуемый порядок разработки

1. **Надёжность хранения:** строгая обработка ошибок шифрования/дешифрования, защита от перезаписи повреждённых данных, миграции и тесты.
2. **Единая модель здоровья:** типы записей, проверка дат/единиц, источник, время, история исправлений, отсутствие молчаливого удаления старых записей.
3. **Единый ввод:** команды чата и формы должны вызывать один локальный use case; извлечение нескольких показателей, preview и подтверждение.
4. **Надёжная AI-платформа:** адаптеры провайдеров, provider-scoped permissions, корректная память, retry, автопрокрутка и управление диалогами.
5. **Полноценная библиотека:** поиск, фильтры, импорт/экспорт файла, документы и OCR.
6. **Здоровье и аналитика:** timeline, выбор метрик, несколько корректных графиков и осторожные объяснения.
7. **Напоминания и интеграции:** только после структурированной модели лекарств и измерений.
8. **Визуальная полировка и выпуск:** доступность, темы, локализация, package ID, подпись, политика конфиденциальности и релизная проверка.

## Проверка после аудита

- Android build: **не запускался**.
- Установка/запуск на устройстве: **не выполнялись в рамках аудита**.
- Автотесты: **не обнаружены**.
- GitHub Actions / CI: **не обнаружены**.
- Последний ручной smoke-test от пользователя ранее проходил на предшествующей версии; он не подтверждает последние изменения.

Главная рекомендация: не расширять количество вкладок и AI-агентов, пока не устранены риски сохранности данных и не введена надёжная модель записей. Именно это превратит VITAL из работающего прототипа в продукт, которому можно доверять.

## Remediation update — 2026-12-09

### Completed in source (not yet device-tested)
- Added strict Result-based AES-GCM encrypt/decrypt methods for the health archive.
- Strict archive reads now distinguish a genuinely absent archive from unreadable ciphertext, invalid JSON, and malformed records.
- Strict decryption checks for the existing Android Keystore key and does not silently generate a replacement key when an old archive cannot be decrypted.
- Health record save and delete now read the existing archive first and abort on read/decryption/parse errors.
- Encryption and SharedPreferences commit failures are surfaced; the previous archive is not replaced when encryption fails.
- Removed the silent 300-record truncation from health archive writes.
- Export now fails visibly instead of exporting a misleading empty archive after a read failure.
- Health, Data, and Home screens surface archive read errors; Data screen blocks ordinary save/delete while the archive is unreadable.
- AI explicit-save, confirmation-save, and “save answer as note” flows now report failure instead of claiming that a record was saved.
- Explicit “delete all records” remains available as a deliberate destructive action and reports whether Android confirmed the removal.

### Remaining limitations
- The archive is still one encrypted JSON value in SharedPreferences. A transactional SQLite/Room migration, versioned schema, recoverable backup/export flow, and corruption-recovery UX are still needed.
- The legacy read-only load() accessor remains for compatibility and returns an empty list on failure. New code that makes decisions or performs mutations should use loadResult(); mutations already use the strict path.
- SharedPreferences is not an ideal long-term store for a growing medical history. Although the 300-record truncation is removed, storage size and write latency still need a database migration.
- No Android build, emulator run, or device smoke test has been performed for this remediation. Static source checks only; CodeAssist compatibility must be confirmed by the user’s next build/device test.


## Product implementation update — 2026-12-09

The following audit findings now have source-level implementations. These changes have **not yet been compiled or device-tested**.

### Implemented
- Personal library: dynamic category filters, full-text search across title/value/unit/notes/category/source/date, newest/oldest sorting, and strict ISO date validation for newly saved or edited entries.
- Backup export: creates a real JSON file using Android's document picker rather than only sharing JSON text.
- Backup restore: validates the VITAL export marker and record structure, limits input to 5 MB / 10,000 records, and merges by stable record ID. Existing records are not overwritten. The restore path aborts if the current archive cannot be read safely.
- Reminders: encrypted local reminder storage, one-time and daily alarms, Android notification channel, notification permission request on Android 13+, reboot rescheduling, and neutral lock-screen notification content. Android may delay delivery under battery optimization; exact delivery time is not guaranteed.
- AI chat UX: autoscroll, retry of the last failed cloud request without duplicating the user message, and confirmation before clearing the current conversation.
- VITAL Brain now uses strict archive reads when preparing context and refuses to proceed if the personal archive is unreadable, rather than silently treating a storage error as an empty archive.

### Still open
- These source changes still require a successful CodeAssist build and real-device smoke test.
- The encrypted record/reminder stores remain JSON blobs in SharedPreferences; migrate to a transactional database with schema migrations and recovery tooling.
- Add a proper preview step before importing a backup, plus export of the complete app state (conversation, reminders, provider settings) only where privacy and key portability can be handled safely.
- Improve analytics with user-selectable metrics, date ranges, correct numeric parsing and clear units.
- Implement provider-specific API adapters, provider health checks, model capability metadata and robust cancellation/retry policies.
- Improve AI memory with stable message IDs and compaction checkpoints; current extractive summary can still drift after transcript retention limits.
- Add multi-conversation management, data correction history, typed records, document import/OCR, Health Connect integration, theme/language controls and accessibility review.
- Review reminder behavior on the target Android device, especially notification permission, reboot behavior, battery optimization and timezone changes.

### Verification status
- User confirmed that the previous installed build worked before this implementation batch.
- GitHub source updates completed; no Android build, emulator run or post-change device test was available from this environment.
- Do not treat this implementation batch as release-ready until it has been built and exercised on the user's CodeAssist/device setup.
