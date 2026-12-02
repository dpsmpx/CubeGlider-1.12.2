# Minecraft 1.12.2 Mods

Коллекция самостоятельных модов для Minecraft Java Edition **1.12.2** и Forge.

![Minecraft](https://img.shields.io/badge/Minecraft-1.12.2-62A744)
![Forge](https://img.shields.io/badge/Forge-14.23.5.2860-DF783D)
![Java](https://img.shields.io/badge/Java-8-5382A1)

## Каталог модов

| Мод | Описание | Документация | Скачать |
| --- | --- | --- | --- |
| **CubeGlider** | Планер, управление взглядом и выносливость | [README и игровые скриншоты](CubeGlider/README.md) | [v1.0.0](https://github.com/dpsmpx/CubeGlider-1.12.2/releases/tag/v1.0.0) |
| **CubeMove** | Перекаты, подъём на блоки и наклоны | [README и игровые скриншоты](CubeMove/README.md) | [Releases](https://github.com/dpsmpx/CubeGlider-1.12.2/releases) · [CI](https://github.com/dpsmpx/CubeGlider-1.12.2/actions/workflows/cubemove.yml) |
| **Skillful** | Развитие навыков, уровни и очки персонажа | [README и игровые скриншоты](Skillful/README.md) | [Releases](https://github.com/dpsmpx/CubeGlider-1.12.2/releases) · [CI](https://github.com/dpsmpx/CubeGlider-1.12.2/actions/workflows/skillful.yml) |
| **CWChar** | Создание персонажа, классы, внешность | [README и игровые скриншоты](CWChar/README.md) | [Releases](https://github.com/dpsmpx/CubeGlider-1.12.2/releases) · [CI](https://github.com/dpsmpx/CubeGlider-1.12.2/actions/workflows/cwchar.yml) |

## Направление проекта

Моды образуют независимые компоненты RPG в духе Cube World: подвижность и перекаты, планирование, развитие навыков, классы и кубическая внешность персонажа. Цель — согласованное ощущение приключения и прогрессии, а не точное копирование оригинальной игры. Каждый мод можно использовать отдельно. Совместимость развивается и проверяется отдельным [интеграционным CI](.github/workflows/collection.yml): все четыре мода одновременно загружаются в реальном Forge-клиенте с интегрированным сервером. [Правила взаимодействия и план проверки](docs/collection-design.md).

## Установка

Установите Minecraft Forge 1.12.2 и Java 8. Скачайте нужный мод из [Releases](https://github.com/dpsmpx/CubeGlider-1.12.2/releases) и положите его JAR в папку `mods`. Требования клиента и сервера указаны в README соответствующего мода.

## Разработка

Каждый мод располагается в своей папке с независимыми исходниками, Gradle Wrapper, документацией, реальными скриншотами и сборкой. GitHub Actions остаются в корневой папке `.github/workflows/`. Релизы разных модов имеют отдельные теги; исторический тег CubeGlider `v1.0.0` сохранён без изменений.

```text
CubeGlider/
  README.md
  src/
  docs/screenshots/
  gradlew
CubeMove/
  README.md
  src/
  docs/screenshots/
  gradlew
Skillful/
  README.md
  src/
  docs/screenshots/
  gradlew
CWChar/
  README.md
  src/
  docs/screenshots/
  gradlew
.github/workflows/
README.md
```

Чтобы собрать конкретный мод, перейдите в его папку и запустите `./gradlew clean build reobfJar` (JDK 8).

[Все релизы](https://github.com/dpsmpx/CubeGlider-1.12.2/releases) · [CI](https://github.com/dpsmpx/CubeGlider-1.12.2/actions) · [Сообщить об ошибке](https://github.com/dpsmpx/CubeGlider-1.12.2/issues)

---

Independent Minecraft 1.12.2 Forge mods. Each module contains its own source, README, real screenshots, and Gradle build. See the catalog above.
