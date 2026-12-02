[← Все моды Minecraft 1.12.2](../README.md)

<div align="center">

<img src="src/main/resources/assets/cubeglider/textures/items/glider.png" width="72" alt="CubeGlider item icon">

# CubeGlider

**Планер в духе Cube World для Minecraft Java Edition 1.12.2**

[![Forge 1.12.2 CI](https://github.com/dpsmpx/CubeGlider-1.12.2/actions/workflows/build.yml/badge.svg?branch=main)](https://github.com/dpsmpx/CubeGlider-1.12.2/actions/workflows/build.yml)
![Minecraft](https://img.shields.io/badge/Minecraft-1.12.2-62A744)
![Forge](https://img.shields.io/badge/Forge-14.23.5.2860-DF783D)
![Java](https://img.shields.io/badge/Java-8-5382A1)
![Version](https://img.shields.io/badge/version-1.0.0-4C8DC7)

[Установка](#установка) · [Управление](#управление) · [Крафт](#крафт) · [Настройки](#настройки) · [Сборка](#сборка) · [English](#english)

</div>

CubeGlider добавляет отдельный предмет-планер для управляемого спуска с высоты. Раскрывайте крыло повторным нажатием прыжка, выбирайте направление взглядом и следите за запасом выносливости. Мод не заменяет ванильные элитры и не требует сторонних модов, кроме Forge.

## Как выглядит мод

<!-- SCREENSHOT_GALLERY_START -->
*Кадры из настоящего клиента Minecraft 1.12.2, снятые автоматически в тестовом мире.*

<img src="docs/screenshots/glider.png" alt="Планер в полёте" width="100%">

<img src="docs/screenshots/crafting.png" alt="Рецепт на верстаке" width="100%">
<!-- SCREENSHOT_GALLERY_END -->

## Возможности

- Раскрытие и складывание планера одной клавишей — обычный прыжок.
- Плавное управление направлением и скоростью снижения взглядом.
- Выносливость с цветной полоской под прицелом; восстановление на земле и медленнее в воздухе.
- В творческом режиме выносливость бесконечна.
- Защита от урона при падении во время планирования и непосредственно после него.
- Анимированное раскрытие крыла над персонажем, две лямки и синхронизация состояния для других игроков.
- Приоритет ванильных элитр, настройки предмета, физики и выносливости.

## Установка

| Компонент | Версия |
| --- | --- |
| Minecraft Java Edition | 1.12.2 |
| Minecraft Forge | 14.23.5.2860 |
| Java | 8 |
| CubeGlider | 1.0.0 |

1. Установите [Forge для Minecraft 1.12.2](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.12.2.html).
2. Скачайте универсальный JAR из [Releases](https://github.com/dpsmpx/CubeGlider-1.12.2/releases/tag/v1.0.0): `CubeGlider-1.12.2-1.0.0.jar`.
3. **Клиент:** положите JAR в папку `mods` профиля Minecraft и запустите Forge.
4. **Выделенный сервер:** установите тот же JAR в папку `mods` сервера Forge 1.12.2. Перезапустите сервер. Все подключающиеся игроки должны иметь ту же версию мода.

Для одиночной игры достаточно установки на клиент. Отдельная серверная сборка не нужна.

Последние сборки: [Actions](https://github.com/dpsmpx/CubeGlider-1.12.2/actions/workflows/build.yml). Компиляция, модульные тесты, запуск клиента с интегрированным сервером, крафт и раскрытие планера проверены. Отдельный выделенный сервер и полноценный мультиплеер пока не испытаны.

## Управление

| Действие | Результат |
| --- | --- |
| Прыгнуть или сойти с уступа | Начать падение |
| Отпустить пробел, затем нажать и удерживать его при падении | Раскрыть планер |
| Смотреть вверх | Более медленный и пологий спуск |
| Смотреть вниз | Ускоренное пикирование |
| Отпустить пробел или присесть | Сложить планер |

Предмет должен находиться в хотбаре или во второй руке. При надетых элитрах используется ванильная механика.

## Крафт

На верстаке: **3 кожи + 3 палки + 1 нить → 1 планер**.

| | | |
| :---: | :---: | :---: |
| Кожа | Кожа | Кожа |
| Палка | Нить | Палка |
| — | Палка | — |

ID предмета: `cubeglider:glider`.

## Настройки

После первого запуска откройте `config/cubeglider.cfg`.

| Параметр | По умолчанию | Назначение |
| --- | ---: | --- |
| `requireGliderItem` | `true` | Требовать предмет в хотбаре или второй руке |
| `showStaminaBar` | `true` | Показывать индикатор выносливости |
| `glideSpeed` | `0.5` | Базовая скорость в блоках за тик |
| `sinkSpeed` | `0.08` | Базовое снижение в блоках за тик |
| `maxStamina` | `100` | Максимум выносливости |
| `staminaDrain` | `0.4` | Расход за тик полёта |
| `staminaRegenGround` | `1.5` | Восстановление на земле за тик |
| `staminaRegenAir` | `0.2` | Восстановление в воздухе со сложенным планером |
| `minStaminaToStart` | `15` | Минимум для раскрытия |

Скорость и снижение берутся из клиентского конфига; выносливость проверяется сервером. Для одинакового поведения рекомендуется согласовать настройки клиента и сервера. При стандартных настройках полного запаса хватает примерно на 12,5 секунды непрерывного планирования.

## Сборка

Необходима JDK 8. Gradle Wrapper входит в репозиторий; отдельная установка Gradle не нужна.

```bash
git clone https://github.com/dpsmpx/CubeGlider-1.12.2.git
cd CubeGlider-1.12.2/CubeGlider
./gradlew clean build reobfJar
```

Windows: `gradlew.bat clean build reobfJar`.

Результат: `build/libs/CubeGlider-1.12.2-1.0.0.jar`.

- `./gradlew runClient` — тестовый клиент.
- `./gradlew runServer` — тестовый сервер (EULA нужно принять самостоятельно).
- `./gradlew test` — модульные тесты.

ForgeGradle 5.1.77 · Gradle 7.6.4 · MCP stable_39.

## Структура проекта

```text
src/main/java/com/cubeglider/
  client/       Управление, HUD, модель и анимация
  server/       Проверка полёта и синхронизация
  network/      Сетевые сообщения
  item/         Предмет-планер
  proxy/        Клиентская и общая инициализация
src/main/resources/
  assets/       Текстуры, рецепт и локализация
src/test/       Модульные тесты
docs/           Игровые скриншоты
tools/          Вспомогательные инструменты проверки
../.github/     CI
```

Об ошибках сообщайте через [Issues](https://github.com/dpsmpx/CubeGlider-1.12.2/issues/new), указывая версии Minecraft/Forge, шаги воспроизведения и лог `logs/latest.log`.

---

## English

**CubeGlider** is a Cube World-inspired hang glider mod for Minecraft Java 1.12.2 (Forge 14.23.5.2860).

Craft a glider using three leather, three sticks and one string. Keep it in your hotbar or off hand. Jump or step off a ledge, release jump, then press and hold jump while falling. Look up for a slower descent or down to dive. Release jump or sneak to fold the glider. Stamina regenerates on the ground and more slowly in the air; creative players have unlimited stamina. Elytra takes priority.

[Download the universal JAR from Releases](https://github.com/dpsmpx/CubeGlider-1.12.2/releases/tag/v1.0.0). Place it in your Forge profile's `mods` folder. For multiplayer, use the same JAR on the dedicated server and all clients. Build from source using JDK 8 and `./gradlew build`.

Inspired by Cube World. This is an independent fan project.
