[← Все моды](../README.md)

# CubeMove

![Minecraft](https://img.shields.io/badge/Minecraft-1.12.2-62A744) ![Forge](https://img.shields.io/badge/Forge-14.23.5.2860-DF783D) ![Java](https://img.shields.io/badge/Java-8-5382A1) [![CI](https://github.com/dpsmpx/CubeGlider-1.12.2/actions/workflows/cubemove.yml/badge.svg?branch=main)](https://github.com/dpsmpx/CubeGlider-1.12.2/actions/workflows/cubemove.yml)

**Движение в духе Cube World.** Независимый мод, добавляющий перекат, плавный подъём на блоки и наклоны персонажа.

## Игровые скриншоты

<!-- SCREENSHOT_GALLERY_START -->
*Настоящие кадры из Minecraft 1.12.2 в тестовом мире.*

<img src="docs/screenshots/roll.png" alt="CubeMove: roll" width="100%">

<img src="docs/screenshots/step.png" alt="CubeMove: step" width="100%">
<!-- SCREENSHOT_GALLERY_END -->

## Возможности

- **Перекат (Left Alt):** направление по WASD, без движения — по взгляду. Рывок с затуханием, кувырок модели, блокировка обычного ввода и небольшая трата сытости. Сервер проверяет неуязвимость к ударам и снарядам. Другие игроки видят перекат.
- **Подъём на блок:** шаг на блок высотой 1 без прыжка с плавным подъёмом камеры.
- **Наклоны:** тело наклоняется по движению, в первом лице лёгкий крен камеры при движении боком.
- **Скорость:** бонус 15%, улучшенное управление в воздухе и стабилизация поля зрения.

Это механика, вдохновлённая Cube World, а не точная копия оригинала.

## Управление

| Клавиша | Действие |
| --- | --- |
| WASD | Направление движения |
| Left Alt | Перекат, переназначается в категории Cube Move |
| F5 | Вид от третьего лица |

## Настройки

Файл `config/cubemove.cfg` создаётся после первого запуска.

| Параметр | По умолчанию | Эффект |
| --- | --- | --- |
| stepHeight | 1.0 | Высота шага в блоках |
| speedBonus | 0.15 | Прибавка скорости |
| airControl | 0.035 | Управление в воздухе |
| durationTicks | 12 | Длительность переката (0,6 с) |
| cooldownTicks | 24 | Перезарядка от начала (1,2 с) |
| startSpeed | 0.55 | Начальная скорость в блоках/тик |
| exhaustion | 0.15 | Расход сытости |
| invulnerable | true | Защита от ударов и снарядов |
| smoothStepCamera | true | Сглаживание высоты камеры |
| stepSmoothSpeed | 8.0 | Скорость сглаживания |
| leanEnabled | true | Наклоны тела |
| leanPerSpeed / leanMax | 55 / 16 | Сила и предел наклона |
| cameraTilt | 14 | Крен; отрицательное значение меняет направление |
| stableFov | true | Компенсация влияния скорости на FOV |

## Установка и сборка

Требования: Minecraft Java Edition 1.12.2, Forge 14.23.5.2860, Java 8. Один JAR для клиента и сервера: установите его в папку `mods` обеих сторон. Для одиночной игры достаточно клиента.

[Сборки GitHub Actions](https://github.com/dpsmpx/CubeGlider-1.12.2/actions/workflows/cubemove.yml): артефакт `CubeMove-jar`. Проверенные версии публикуются в [Releases](https://github.com/dpsmpx/CubeGlider-1.12.2/releases) с тегами `cubemove-v<версия>`.

```bash
cd CubeMove
./gradlew clean build reobfJar
```

Windows: `gradlew.bat clean build reobfJar`. Gradle Wrapper 7.6.4, ForgeGradle 5.1.77, MCP stable_39. Результат: `build/libs/cubemove-1.0.0.jar`. Для разработки: `./gradlew runClient`.

## Проверка

Исходники импортированы из оригинального архива. CI компилирует мод и запускает клиент с интегрированным сервером в тестовом мире. Полная проверка выделенного сервера, сетевой игры и совместной работы с другими модами ещё требуется.

## English

CubeMove adds a dodge roll (Left Alt), one-block step-up, smooth camera motion, player leaning, faster movement and stable FOV. Install the same JAR on Forge clients and servers.
