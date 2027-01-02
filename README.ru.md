<div align="center">
  <h1><img src="docs/banner.svg" width="100%" alt="Streams Reflowing: Banks &amp; Beyond"></h1>
  <p><strong>Minecraft Java 1.21.1 &nbsp; · &nbsp; NeoForge 21.1.235+ (21.1.x) &nbsp; · &nbsp; Java 21</strong></p>
  <p><strong><a href="https://github.com/KeinoxXX/streams-reflowing-banks-and-beyond/releases/download/v1.1.0/streams-reflowing-banks-and-beyond-1.21.1-neoforge-1.1.0.jar">↓ Скачать 1.1.0 Beta (.jar)</a> &nbsp; · &nbsp; Обязателен <a href="https://modrinth.com/mod/streams-reflowing/versions">Streams Reflowing</a> 3.0.0-pre218 – 3.0.0-pre388</strong><br>
  <strong><a href="docs/BUILD.md">Сборка из исходников</a></strong> · <a href="CHANGELOG.md">Что нового в 1.1.0</a></p>
  <p>Проверены в игре &nbsp; <a href="https://modrinth.com/mod/streams-reflowing/version/qAtzf8W8">pre218</a> · <a href="https://modrinth.com/mod/streams-reflowing/version/hm5G9EGY">pre339</a> · <a href="https://modrinth.com/mod/streams-reflowing/version/Pr7Blh9T">pre343</a> · <a href="https://modrinth.com/mod/streams-reflowing/version/eeknEMlB">pre358</a> · <a href="https://modrinth.com/mod/streams-reflowing/version/eBfUWuwL">pre380</a> · <a href="https://modrinth.com/mod/streams-reflowing/version/Haj95a0H">pre383</a> · <a href="https://modrinth.com/mod/streams-reflowing/version/d3oTsZwh">pre386</a> · <a href="https://modrinth.com/mod/streams-reflowing/version/VzSxEboM">pre388</a><br>
  Другие сборки в этом диапазоне не проверялись.</p>
  <p><a href="https://github.com/KeinoxXX/streams-reflowing-banks-and-beyond/releases">Все версии</a> &nbsp; · &nbsp; <a href="https://modrinth.com/mod/streams-reflowing-banks-and-beyond">Modrinth</a> &nbsp; · &nbsp; <a href="https://github.com/KeinoxXX/streams-reflowing-banks-and-beyond/issues/new/choose">Сообщить об ошибке</a> &nbsp; · &nbsp; <a href="README.md">English</a></p>
</div>

**Streams Reflowing: Banks & Beyond** подбирает оформление берегов для 60 биомов из девяти модов. Аддон также убирает течение в закрытых бассейнах и помогает вытащить улов из быстрой воды. Это неофициальное дополнение для [Streams Reflowing](https://modrinth.com/mod/streams-reflowing) от nicejohn.

[Установка](#установка-и-настройки) · [Что меняется](#что-меняется-в-игре) · [До и после](#сравнение-в-бассейне) · [Совместимость](#совместимость-с-другими-модами) · [Поддержка](#модпаки-и-поддержка)

## Установка и настройки

1. Для Minecraft Java 1.21.1 нужны Java 21 и NeoForge версии 21.1.235 или новее в ветке 21.1.
2. Поместите **Banks & Beyond** и **одну из проверенных сборок Streams Reflowing** в папку `mods`. Reflowing Core уже входит в Streams Reflowing.
3. Для сетевой игры установите одинаковые версии обоих модов на сервере и у всех игроков.
4. Откройте **Reflowing → Исправления**, чтобы настроить каждое исправление отдельно. Если вы создаёте течение в маленьких бассейнах жезлом Flow Wand, отключите **«Стоячая вода в закрытых бассейнах»**.

Если в папке `mods` уже есть аддон с ID `srfixes`, замените его JAR. Настройки можно оставить. Перед обновлением генератора сделайте резервную копию мира.

## Что меняется в игре

- **Берега.** В режимах Hydraulic и Classic материал берега зависит от биома. Для ручьёв предусмотрено 11 вариантов оформления. В мирах, созданных на pre383 и новее, водопады в режиме Hydraulic больше не покрывают мхом вулканические берега и красный песок в новых чанках.
- **Бассейны.** Чтобы вода успокоилась, сделайте сплошные стенки и дно. Заполните бассейн блоками-источниками воды на глубину **в один блок**. Максимальный размер бассейна составляет **5×5 блоков**. Если убрать стенку, течение вернётся.
- **Рыбалка.** При подсечке улов приподнимается над водой, чтобы его не унесло течением. Для этого над поверхностью должно быть свободное место.
- **Игра на сервере.** Пока вы подключены, действуют правила сервера для бассейнов, рыбалки и защиты дирижаблей. После выхода снова работают ваши настройки. Отображение пены на водопадах вы всегда настраиваете сами.

### Сравнение в бассейне

В обоих запусках стопка красной шерсти появлялась над морским фонарём в центре одного и того же бассейна 5×5. На скриншотах видно её положение **через 80 игровых тиков**. Менялась только настройка **«Стоячая вода в закрытых бассейнах»**.

| До · Исправление выключено | После · Исправление включено |
| :---: | :---: |
| [![Течение унесло шерсть в дальний угол](docs/pool-before.png)](docs/pool-before.png) | [![Шерсть осталась над морским фонарём](docs/pool-after.png)](docs/pool-after.png) |
| Шерсть унесло в дальний угол. | Шерсть осталась в центре. |

*Снимки тестовой сборки · Streams Reflowing 3.0.0-pre343 · NeoForge 21.1.268*

## Совместимость с другими модами

Для исправлений рыбалки и течений достаточно Streams Reflowing и аддона. Все моды из таблицы необязательны. **Берега, пещеры и постройки меняются только в новых чанках.**

| Необязательный мод | Версия из тестов | Что меняется | Где действует |
| --- | --- | --- | --- |
| [Biomes O’ Plenty](https://modrinth.com/mod/biomes-o-plenty) | 21.1.0.15 | В Gravel Beach сохраняется гравий, а у вулканов появляются базальт и чернит. При усилении растительности жерла горячих источников пропускаются. | Только новые чанки |
| [Regions Unexplored](https://modrinth.com/mod/regions-unexplored) | 0.6.3 | У тропических рек песчаное дно, у болот илистые берега. Дополнительная генерация растений пропускает кальцитовые бассейны и пепловые жерла. | Только новые чанки |
| [Nature’s Spirit](https://modrinth.com/mod/natures-spirit) | 2.4.3 | Берега сохраняют розовый и красный песок, белые скалы и почву болот. | Только новые чанки |
| [Terralith](https://modrinth.com/datapack/terralith) | 2.6.2 | Базальтовые, гранитные и белые скалы, гравийные пляжи и тёплые реки получают разные материалы. Выбранные водопады и источники исключены из повторной генерации растений. | Только новые чанки |
| [Oh The Biomes We’ve Gone](https://modrinth.com/mod/oh-the-biomes-weve-gone) | 2.7.0 | В Rainbow Beach и Dacite Shore сохраняются местные породы и цвета. Для подводных растений подходят новые виды песка и грунта. | Только новые чанки |
| [River Redux](https://modrinth.com/mod/river-redux) | 0.4.0 | Все три биома получают речной тег. В Gravelly River используется гравий, в Sandy River и Tropical River – песок. | Только новые чанки |
| [Climate Rivers](https://modrinth.com/mod/climate-rivers) | 21.1.3 | В холодных реках появляются гравий и камень, в тёплых – песок. | Только новые чанки |
| [CliffTree](https://modrinth.com/mod/clifftree) | 3.3 backport + [VanillaBackport 1.2.2](https://modrinth.com/mod/vanillabackport) | Исправлен вылет при генерации Sulfur Caves. Гранит и диорит сохраняются на каменистых берегах. В тропических реках появляется ил. | Только новые чанки |
| [Wythers’ Expanded Ecosphere](https://modrinth.com/mod/expanded-ecosphere) | 3.4.7 | Для пустынных и илистых рек, гравийных отмелей и кальцитовых берегов подобраны местные материалы. Tropical Forest River получает речной тег. | Только новые чанки |
| [YUNG’s Cave Biomes](https://modrinth.com/mod/yungs-cave-biomes) | 3.1.1 | В Frosted Caves и Lost Caves сохраняются местные растения и оформление берегов. | Только новые чанки |
| Alex’s Caves | 2.0.10 | В четырёх пещерных биомах сохраняются естественные берега. Streams Reflowing пропускает восемь элементов декора, чтобы они не появлялись дважды. | Только новые чанки |
| [When Dungeons Arise](https://modrinth.com/mod/when-dungeons-arise) | 2.1.68 | Дирижабли Heavenly Rider, Heavenly Challenger и Heavenly Conqueror остаются целыми, если появляются высоко над ручьями. | Только новые чанки |
| [Fowl Play](https://modrinth.com/mod/fowlplay) | Нет данных | Течение не уносит водоплавающих птиц. | В любых чанках |
| Particular, Subtle Effects или Effective | Нет данных | Можно оставить один эффект пены на водопадах или совсем отключить пену. | Только на клиенте |

Для девяти модов биомов проверены привязки материалов и тегов на **Streams Reflowing pre388** и **NeoForge 21.1.268**. Alex’s Caves проверялся отдельно на pre218. Выбирайте только сборки и порты для вашего загрузчика и версии игры. Изменения тегов применяются при загрузке данных. Новые материалы появляются при генерации чанков. [Условия проверки](docs/BUILD.md#world-generation).

## Модпаки и поддержка

Неизменённый аддон можно включать в модпаки через зависимости Modrinth или официальные ссылки на скачивание. [Все права защищены (ARR)](docs/LICENSE.ru.md) · [English license](LICENSE)

Иконка с пластырем создана на основе логотипа Streams Reflowing с разрешения nicejohn. Лицензия ARR аддона не распространяется на эту иконку и её копию в баннере. Условия использования исходной графики указаны в [лицензии основного мода](https://modrinth.com/mod/streams-reflowing).

[Сообщить об ошибке на русском или английском](https://github.com/KeinoxXX/streams-reflowing-banks-and-beyond/issues/new/choose). Укажите версии обоих модов и шаги для воспроизведения ошибки. Перед публикацией удалите из логов личные данные.

[Список изменений](CHANGELOG.md) · [SHA-256](SHA256SUMS) · [Сборка и тестирование](docs/BUILD.md)
