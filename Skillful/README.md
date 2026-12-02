[← Все моды](../README.md)

# Skillful

![Minecraft](https://img.shields.io/badge/Minecraft-1.12.2-62A744) ![Forge](https://img.shields.io/badge/Forge-14.23.5.2860-DF783D) ![Java](https://img.shields.io/badge/Java-8-5382A1) [![CI](https://github.com/dpsmpx/CubeGlider-1.12.2/actions/workflows/skillful.yml/badge.svg?branch=main)](https://github.com/dpsmpx/CubeGlider-1.12.2/actions/workflows/skillful.yml)

**Навыки, которые растут от использования.** Отдельный уровень персонажа, восемь развиваемых навыков, очки и бонусы.

## Игровые скриншоты

<!-- SCREENSHOT_GALLERY_START -->
*Настоящие кадры из Minecraft 1.12.2 в тестовом мире.*

<img src="docs/screenshots/hud.png" alt="Skillful: hud" width="100%">

<img src="docs/screenshots/skills.png" alt="Skillful: skills" width="100%">
<!-- SCREENSHOT_GALLERY_END -->

## Как это работает

Навыки получают опыт от действий в игре. Опыт навыка увеличивает уровень персонажа, а доля опыта (20% по умолчанию) идёт в обычный опыт Minecraft. За повышение уровня персонажа начисляется очко навыка; клавиша **K** открывает окно, кнопка «+» увеличивает выбранный навык на один уровень. При наведении на строку видны бонусы. Прогресс сохраняется в capability/NBT игрока.

| Навык | Как растёт | Бонус за уровень по умолчанию |
| --- | --- | --- |
| Горное дело | Добыча киркой | +1,5% скорости; +0,5% шанс двойного дропа |
| Дровосек | Рубка топором | +1,5% скорости; +0,5% двойного дропа |
| Земляные работы | Копание лопатой | +1,5% скорости; +0,5% двойного дропа |
| Земледелие | Созревший урожай, арбузы, тыквы, разведение животных | +0,5% двойного дропа |
| Ближний бой | Удары по мобам | +1% урона |
| Стрельба из лука | Попадания стрелами | +1% урона |
| Стойкость | Получение урона | −0,5% урона (предел −60%) |
| Атлетика | Спринт | +0,3% скорости; −0,06 блока падения |

В творческом режиме опыт не начисляется. Оригинальный мод запоминает поставленные блоки в памяти (до 16384 на измерение); после перезапуска сервера эта защита не сохраняется.

## Настройки

Файл `config/skillful.cfg`.

| Параметр | По умолчанию |
| --- | ---: |
| maxSkillLevel | 50 |
| maxCharacterLevel | 100 |
| pointsPerLevel | 1 |
| skillXpMultiplier | 1.0 |
| characterXpRatio | 1.0 |
| vanillaXpRatio | 0.2 |
| effectMultiplier | 1.0 |
| showHud | true |

Кривые XP определены в `SkillMath.java`. Для корректного интерфейса параметры клиента и сервера должны совпадать. Клавишу K можно переназначить.

## Установка и сборка

Требования: Minecraft Java Edition 1.12.2, Forge 14.23.5.2860, Java 8. Один JAR для клиента и сервера: установите его в папку `mods` обеих сторон. Для одиночной игры достаточно клиента.

[Сборки GitHub Actions](https://github.com/dpsmpx/CubeGlider-1.12.2/actions/workflows/skillful.yml): артефакт `Skillful-jar`. Проверенные версии публикуются в [Releases](https://github.com/dpsmpx/CubeGlider-1.12.2/releases) с тегами `skillful-v<версия>`.

```bash
cd Skillful
./gradlew clean build reobfJar
```

Windows: `gradlew.bat clean build reobfJar`. Gradle Wrapper 7.6.4, ForgeGradle 5.1.77, MCP stable_39. Результат: `build/libs/Skillful-1.12.2-1.0.0.jar`. Для разработки: `./gradlew runClient`.

## Проверка

Исходники импортированы из оригинального архива. CI собирает мод и проверяет настоящий клиент Forge с интегрированным сервером, HUD и интерфейс навыков. Полная проверка выделенного сервера, сохранения в реальном игровом сеансе и совместной работы с другими модами ещё требуется.

## English

Eight practice-based skills, independent character XP and levels, skill points, bonuses and a HUD. Press K to open the skills window. Install the same JAR on Forge clients and servers.
