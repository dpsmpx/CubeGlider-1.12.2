[← Все моды](../README.md)

# CWChar — Cube Character Creation

**Создание персонажа и RPG-классы в духе Cube World для Minecraft 1.12.2.**

![Minecraft](https://img.shields.io/badge/Minecraft-1.12.2-62A744) ![Forge](https://img.shields.io/badge/Forge-14.23.5.2860-DF783D) ![Java](https://img.shields.io/badge/Java-8-5382A1) [![CI](https://github.com/dpsmpx/CubeGlider-1.12.2/actions/workflows/cwchar.yml/badge.svg?branch=main)](https://github.com/dpsmpx/CubeGlider-1.12.2/actions/workflows/cwchar.yml)

## Игровые скриншоты

<!-- SCREENSHOT_GALLERY_START -->
*Настоящие кадры из Minecraft 1.12.2 в тестовом мире.*

<img src="docs/screenshots/creation.png" alt="Редактор персонажа" width="100%">

<img src="docs/screenshots/character.png" alt="Персонаж в игровом мире" width="100%">
<!-- SCREENSHOT_GALLERY_END -->

## Создание персонажа

При первом входе открывается редактор. До первого подтверждения Esc не закрывает окно. Внешний вид обновляется в живом предпросмотре; кнопка «Случайно» выбирает случайные параметры.

| Параметр | Варианты |
| --- | --- |
| Класс | Воин, Лучник, Маг, Разбойник |
| Пол | Мужской, женский |
| Причёска | 5 |
| Цвет волос | 10 |
| Цвет кожи | 8 |
| Лицо | 4 |

Кубические однотонные элементы лица, волос и одежды отрисовываются поверх модели игрока. Сервер синхронизирует внешность с другими клиентами. Покрытые бронёй части не перекрываются, пропорции тонких рук Алекс сохраняются.

## Классы и стартовое снаряжение

| Класс | Бонус | Снаряжение при первом создании |
| --- | --- | --- |
| Воин | +6 HP (3 сердца) | Железный меч, щит |
| Лучник | +10% скорости | Лук, 32 стрелы |
| Маг | Огненный посох | Палка с зачарованием «Заговор огня I» и названием «Посох мага» |
| Разбойник | +5% скорости, +0,6 к атрибуту скорости атаки | Каменный меч, 2 жемчуга эндера |

Команда `/character` открывает редактор повторно. Класс и внешность можно изменить, стартовые предметы выдаются только один раз. Данные сохраняются в постоянном NBT игрока и копируются при возрождении.

## Установка и сборка

Minecraft Java Edition 1.12.2, Forge 14.23.5.2860, Java 8. Один универсальный JAR для клиента и сервера: установите один и тот же файл в `mods` обеих сторон. Для одиночной игры достаточно клиента.

[CI и артефакты](https://github.com/dpsmpx/CubeGlider-1.12.2/actions/workflows/cwchar.yml) — `CWChar-jar`. Проверенные версии публикуются в [Releases](https://github.com/dpsmpx/CubeGlider-1.12.2/releases) с тегами `cwchar-v<версия>`.

```bash
cd CWChar
./gradlew clean build reobfJar
```

Windows: `gradlew.bat clean build reobfJar`. Результат: `build/libs/cwchar-1.0.0.jar`. Для запуска: `./gradlew runClient`.

ForgeGradle 5.1.77, Gradle Wrapper 7.6.4, MCP stable_39. Исходный README сохранён в [docs/original-readme.md](docs/original-readme.md); старые инструкции MDK заменены современным Wrapper.

## Совместимость и ограничения

- Мод не заменяет модель руки от первого лица. Интерфейс оригинальной реализации на русском языке.
- Классовые атрибуты имеют отдельные UUID от CubeMove и Skillful; бонусы скорости складываются согласно ванильной формуле атрибутов. Баланс их совместного применения, поведение при перекате/планировании и мультиплеер требуют совместных игровых испытаний.
- Посох — переименованная зачарованная палка, а не отдельная магическая система.
- CI проверяет сборку, сериализацию данных, первый вход, редактор, изменение внешности, бонус воина, стартовые предметы и повторное открытие редактора в настоящем клиенте с интегрированным сервером. Полноценные испытания выделенного сервера и сохранения между игровыми сеансами ещё требуются.

## English

Character creation inspired by Cube World: four classes, configurable hair, colors and faces, live player preview, starter equipment, class attributes and synchronized appearance. Use `/character` to reopen the editor. Install the same JAR on client and server.
