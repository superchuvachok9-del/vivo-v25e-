#!/usr/bin/env python3
"""Fast source-contract checks for VITAL navigation and nutrition V1."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

def source(path: str) -> str:
    return (ROOT / path).read_text(encoding="utf-8")

main = source("app/src/main/kotlin/com/example/vital/MainActivity.kt")
home = source("app/src/main/kotlin/com/example/vital/HomeScreen.kt")
hub = source("app/src/main/kotlin/com/example/vital/HealthHub.kt")
nutrition = source("app/src/main/kotlin/com/example/vital/Nutrition.kt")
components = source("app/src/main/kotlin/com/example/vital/VitalComponents.kt")
health_data = source("app/src/main/kotlin/com/example/vital/HealthDataScreens.kt")

checks = {
    "five primary destinations": 'listOf("Главная", "Питание", "AI", "Здоровье", "Профиль")' in main,
    "custom floating navigation replaces stock Material navigation": "VitalBottomBar(selectedTab = selectedTab" in main and "NavigationBarItem(" not in main,
    "AI is the visually central navigation action": 'Text("✳"' in main and "listOf(0, 1)" in main and "listOf(3, 4)" in main,
    "nutrition is a dedicated destination": "1 -> NutritionScreen" in main,
    "health and library are grouped": "3 -> HealthHubScreen" in main and '"Обзор", "Библиотека"' in hub,
    "home has a direct nutrition route": "onOpenNutrition" in home and "selectedTab = 1" in main,
    "home no longer repeats old promo and category grids": "HeroSignalArtwork" not in home and "HomeCategory" not in home,
    "nutrition diary has separate structured entries": all(x in nutrition for x in ("data class NutritionEntry", "val meal: String", "val protein: Double", "val carbs: Double", "val fat: Double")),
    "nutrition archive uses local encryption": "AiProvider.encryptLocalResult" in nutrition and "AiProvider.decryptLocalResult" in nutrition,
    "nutrition writes verify the existing archive first": "loadResult(context).getOrElse" in nutrition,
    "nutrition backup supports export and restore": "fun exportJsonResult(context: Context)" in nutrition and "fun importJsonResult(context: Context" in nutrition,
    "daily diary has four meal groups": all(x in nutrition for x in ('"Завтрак"', '"Обед"', '"Ужин"', '"Перекус"')),
    "macro energy uses 4/4/9": "protein.coerceAtLeast(0.0) * 4.0" in nutrition and "fat.coerceAtLeast(0.0) * 9.0" in nutrition,
    "nutrition targets are labelled as estimates": "расчётная оценка" in nutrition and "не медицинское назначение" in nutrition,
    "nutrition backup is exposed in Profile": "NutritionStore.exportJsonResult(context)" in health_data and "NutritionStore.importJsonResult(context, json)" in health_data,
    "generic library no longer offers nutrition as a record type": 'listOf("Лабораторный результат", "Препарат или добавка", "Измерение", "Самочувствие", "Питание", "Другое")' not in health_data,
    "navigation icon labels match destinations": 'listOf("Главная", "Питание", "AI", "Здоровье", "Профиль")' in components,
    "profile replaces placeholder with functional control-center hero": "VITAL / CONTROL CENTER" in source("app/src/main/kotlin/com/example/vital/HealthDataScreens.kt") and "AI PROVIDER" in source("app/src/main/kotlin/com/example/vital/HealthDataScreens.kt") and "ВНЕШНИЙ ВИД" not in source("app/src/main/kotlin/com/example/vital/HealthDataScreens.kt"),
    "AI privacy copy includes nutrition isolation": "Дневник питания хранится отдельно" in source("app/src/main/kotlin/com/example/vital/HealthDataScreens.kt"),
    "health record form uses near-full-height layout": ".fillMaxWidth(.98f).fillMaxHeight(.94f)" in source("app/src/main/kotlin/com/example/vital/HealthDataScreens.kt"),
    "health form keeps save actions outside scroll region": "Modifier.weight(1f, fill = true).fillMaxWidth().verticalScroll" in source("app/src/main/kotlin/com/example/vital/HealthDataScreens.kt"),
    "health form errors do not poison archive state": "var formError by remember" in source("app/src/main/kotlin/com/example/vital/HealthDataScreens.kt") and "onFailure { formError = it.message" in source("app/src/main/kotlin/com/example/vital/HealthDataScreens.kt"),
    "nutrition food form supports editing": "editingFood = entry" in source("app/src/main/kotlin/com/example/vital/Nutrition.kt") and "entry.copy(id = previous.id)" in source("app/src/main/kotlin/com/example/vital/Nutrition.kt"),
    "nutrition food form has persistent bottom actions": "Добавить в дневник" in source("app/src/main/kotlin/com/example/vital/Nutrition.kt") and "fillMaxHeight(.94f)" in source("app/src/main/kotlin/com/example/vital/Nutrition.kt"),
    "nutrition goals use guided full-height form": "Калькулятор целей КБЖУ" in source("app/src/main/kotlin/com/example/vital/Nutrition.kt"),
    "profile separates backups from destructive actions": "РЕЗЕРВНЫЕ КОПИИ" in source("app/src/main/kotlin/com/example/vital/HealthDataScreens.kt") and "ОПАСНАЯ ЗОНА" in source("app/src/main/kotlin/com/example/vital/HealthDataScreens.kt"),
    "health overview uses an expressive editorial hero": "Здоровье —\\nэто твоя история." in source("app/src/main/kotlin/com/example/vital/HealthDataScreens.kt") and "Brush.linearGradient" in source("app/src/main/kotlin/com/example/vital/HealthDataScreens.kt"),
    "nutrition forms remain open on save failure": "fun persist(updated: NutritionSnapshot): Boolean" in source("app/src/main/kotlin/com/example/vital/Nutrition.kt") and "if (saved) {" in source("app/src/main/kotlin/com/example/vital/Nutrition.kt"),
    "nutrition form receives save result": "onSave: (NutritionEntry) -> Boolean" in source("app/src/main/kotlin/com/example/vital/Nutrition.kt") and "onSave: (NutritionProfile) -> Boolean" in source("app/src/main/kotlin/com/example/vital/Nutrition.kt"),
    "profile routes to one canonical AI settings destination": "fun ProfileScreen(modifier: Modifier, onOpenAi: () -> Unit)" in health_data and "ProfileScreen(Modifier.padding(padding)) { selectedTab = 2 }" in main and "if (showAiSettings)" not in health_data,
    "reminder form uses full-height layout": "Новое напоминание" in health_data and "fillMaxHeight(.92f)" in health_data,
    "reminder form keeps actions outside scrolling content": "Modifier.weight(1f, fill = true).fillMaxWidth().verticalScroll(rememberScrollState())" in health_data and "Сохранить напоминание" in health_data,
    "reminders use native date and time pickers": "DatePickerDialog(" in health_data and "TimePickerDialog(" in health_data and "readOnly = true" in health_data,
    "AI settings use a near-full-screen workspace": "Подключение AI" in source("app/src/main/kotlin/com/example/vital/AiScreen.kt") and "fillMaxHeight(.96f)" in source("app/src/main/kotlin/com/example/vital/AiScreen.kt"),
    "AI settings scroll independently from persistent footer": "Modifier.weight(1f, fill = true).fillMaxWidth().verticalScroll(rememberScrollState())" in source("app/src/main/kotlin/com/example/vital/AiScreen.kt") and "saveSettings()" in source("app/src/main/kotlin/com/example/vital/AiScreen.kt"),
    "AI settings close only after successful save": 'if (settingsMessage.startsWith("Подключение сохранено")) showSettings = false' in source("app/src/main/kotlin/com/example/vital/AiScreen.kt"),
    "health library cards open a dedicated detail view": "selectedRecord = record" in health_data and "Подробности записи" in health_data,
    "health detail view exposes source and verification status": 'DetailLine("Источник"' in health_data and 'DetailLine("Проверка"' in health_data and 'DetailLine("Заметки"' in health_data,
    "health detail view offers edit and delete actions": "recordPendingDelete = record; selectedRecord = null" in health_data and "Text(\"Изменить\"" in health_data,
    "home is a visual daily dashboard, not a stack of generic cards": "ТВОЙ РИТМ СЕГОДНЯ" in home and "DailyCalorieDial" in home and "QuickAction" in home and "HeroSignalArtwork" not in home,
    "nutrition uses a distinct visual energy hero": "VITAL / NOURISH" in nutrition and "ЭНЕРГИЯ ЗА ДЕНЬ" in nutrition and "Brush.linearGradient" in nutrition,
    "nutrition diary has quick day shortcuts": 'Вчера' in nutrition and 'Сегодня' in nutrition and "selectedDate = date" in nutrition,
    "nutrition meal groups have distinct visual identities": 'val mealMark = when (meal)' in nutrition and "mealEntries.size" in nutrition,
    "health library shows a real archive summary": "ТВОЯ ИСТОРИЯ" in health_data and "records.count { it.verified }" in health_data,
    "profile has a visual control-center hero": "Твоё пространство." in health_data and "Под защитой" in health_data,
    "AI workspace has provider-aware identity": "VITAL INTELLIGENCE" in source("app/src/main/kotlin/com/example/vital/AiScreen.kt") and "Подключи модель, чтобы начать" in source("app/src/main/kotlin/com/example/vital/AiScreen.kt"),
}

failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(f'{"PASS" if ok else "FAIL"}: {name}')
print(f"\n{len(checks) - len(failed)}/{len(checks)} source contracts passed.")
if failed:
    raise SystemExit(1)
