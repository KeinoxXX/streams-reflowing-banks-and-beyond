<div align="center">
  <h1><img src="docs/banner.svg" width="100%" alt="Streams Reflowing: Banks &amp; Beyond"></h1>
  <p><strong>Minecraft Java 1.21.1 &nbsp; · &nbsp; NeoForge 21.1.235+ (21.1.x) &nbsp; · &nbsp; Java 21</strong></p>
  <p><strong><a href="https://github.com/KeinoxXX/streams-reflowing-banks-and-beyond/releases/download/v1.1.0/streams-reflowing-banks-and-beyond-1.21.1-neoforge-1.1.0.jar">↓ Download 1.1.0 Beta (.jar)</a> &nbsp; · &nbsp; Requires <a href="https://modrinth.com/mod/streams-reflowing/versions">Streams Reflowing</a> 3.0.0-pre218 – 3.0.0-pre388</strong><br>
  <strong><a href="docs/BUILD.md">Build from source</a></strong> · <a href="CHANGELOG.md">What’s new in 1.1.0</a></p>
  <p>Tested in game &nbsp; <a href="https://modrinth.com/mod/streams-reflowing/version/qAtzf8W8">pre218</a> · <a href="https://modrinth.com/mod/streams-reflowing/version/hm5G9EGY">pre339</a> · <a href="https://modrinth.com/mod/streams-reflowing/version/Pr7Blh9T">pre343</a> · <a href="https://modrinth.com/mod/streams-reflowing/version/eeknEMlB">pre358</a> · <a href="https://modrinth.com/mod/streams-reflowing/version/eBfUWuwL">pre380</a> · <a href="https://modrinth.com/mod/streams-reflowing/version/Haj95a0H">pre383</a> · <a href="https://modrinth.com/mod/streams-reflowing/version/d3oTsZwh">pre386</a> · <a href="https://modrinth.com/mod/streams-reflowing/version/VzSxEboM">pre388</a><br>
  Other builds in this range are unverified.</p>
  <p><a href="https://github.com/KeinoxXX/streams-reflowing-banks-and-beyond/releases">All releases</a> &nbsp; · &nbsp; <a href="https://modrinth.com/mod/streams-reflowing-banks-and-beyond">Modrinth</a> &nbsp; · &nbsp; <a href="https://github.com/KeinoxXX/streams-reflowing-banks-and-beyond/issues/new/choose">Report a bug</a> &nbsp; · &nbsp; <a href="README.ru.md">Русский</a></p>
</div>

**Streams Reflowing: Banks & Beyond** matches riverbanks to 60 biomes from nine optional mods. It also calms enclosed pools and lifts fishing catches out of the current. This is an unofficial add-on for [Streams Reflowing](https://modrinth.com/mod/streams-reflowing) by nicejohn.

[Installation](#installation-and-settings) · [Gameplay](#gameplay) · [Before and after](#pool-comparison) · [Compatibility](#mod-compatibility) · [Support](#modpacks-and-support)

## Installation and settings

1. Use Minecraft Java 1.21.1 with Java 21 and NeoForge 21.1.235 or newer in the 21.1 series.
2. Put **Banks & Beyond** and **one tested build of Streams Reflowing** in your `mods` folder. Streams Reflowing includes Reflowing Core.
3. For multiplayer, install the same versions of both mods on the server and on each client.
4. Open **Reflowing → Fixes** to adjust each fix. If you use a Flow Wand to create currents in small pools, turn off **Still water in enclosed pools**.

If you already have a JAR with the mod ID `srfixes`, replace it and keep your settings. Back up your world before updating the generator.

## Gameplay

- **Riverbanks.** In Hydraulic and Classic modes, streams use one of 11 bank styles to match the surrounding biome. In worlds created with pre383 or later, Hydraulic waterfalls leave volcanic rock and red sand free of added moss in new chunks.
- **Enclosed pools.** To stop the current, use water source blocks, solid walls and a solid floor. The water must be **one block deep** and cover at most **5×5 blocks**. Open a wall to let the current return.
- **Fishing.** When you reel in, your catch lifts clear of the current if there’s room above the water.
- **Multiplayer.** The server’s settings for pools, fishing and airship protection apply while you’re connected. Your own settings return when you leave. You always control waterfall foam.

### Pool comparison

In both runs, a stack of red wool started over the sea lantern in the same 5×5 pool. These in-game screenshots show its position **80 ticks later**. Only **Still water in enclosed pools** changed between runs.

| Before · Fix off | After · Fix on |
| :---: | :---: |
| [![The current carried the wool to the far corner](docs/pool-before.png)](docs/pool-before.png) | [![The wool stayed over the sea lantern](docs/pool-after.png)](docs/pool-after.png) |
| The wool drifted to the far corner. | The wool stayed in the center. |

*Captured during development · Streams Reflowing 3.0.0-pre343 · NeoForge 21.1.268*

## Mod compatibility

All integrations below are optional. You only need Streams Reflowing and this add-on for the pool and fishing fixes. **Riverbank, cave and structure changes apply only to newly generated chunks.**

| Optional mod | Version tested in development | What changes | Applies to |
| --- | --- | --- | --- |
| [Biomes O’ Plenty](https://modrinth.com/mod/biomes-o-plenty) | 21.1.0.15 | Gravel Beach keeps its gravel. Volcanic streams use basalt and blackstone. Hot spring vents are excluded from extra vegetation passes. | New chunks only |
| [Regions Unexplored](https://modrinth.com/mod/regions-unexplored) | 0.6.3 | Tropical rivers have sandy beds and marshes have muddy banks. Extra vegetation passes skip calcite pools and ash vents. | New chunks only |
| [Nature’s Spirit](https://modrinth.com/mod/natures-spirit) | 2.4.3 | Banks follow local pink and red sands, white cliffs and wetland soil. | New chunks only |
| [Terralith](https://modrinth.com/datapack/terralith) | 2.6.2 | Basalt, granite and white cliffs keep their local rock. Gravel beaches and warm rivers get distinct sediments. Extra vegetation passes skip selected waterfalls and springs. | New chunks only |
| [Oh The Biomes We’ve Gone](https://modrinth.com/mod/oh-the-biomes-weve-gone) | 2.7.0 | Rainbow Beach and Dacite Shore keep their local materials. Underwater plants recognize more sand and soil types. | New chunks only |
| [River Redux](https://modrinth.com/mod/river-redux) | 0.4.0 | All three biomes count as rivers. Gravelly River gets gravel, while Sandy River and Tropical River get sand. | New chunks only |
| [Climate Rivers](https://modrinth.com/mod/climate-rivers) | 21.1.3 | Cold rivers get gravel and stone. Warmer channels get sand. | New chunks only |
| [CliffTree](https://modrinth.com/mod/clifftree) | 3.3 backport + [VanillaBackport 1.2.2](https://modrinth.com/mod/vanillabackport) | Fixes a crash when generating Sulfur Caves with VanillaBackport. Granite and diorite shores keep their rock. Tropical rivers have muddy beds. | New chunks only |
| [Wythers’ Expanded Ecosphere](https://modrinth.com/mod/expanded-ecosphere) | 3.4.7 | Desert channels, muddy rivers, gravel bars and calcite coasts use local materials. Tropical Forest River gets the river tag. | New chunks only |
| [YUNG’s Cave Biomes](https://modrinth.com/mod/yungs-cave-biomes) | 3.1.1 | Frosted Caves and Lost Caves keep their own shoreline plants and decorations. | New chunks only |
| Alex’s Caves | 2.0.10 | Four cave biomes keep their own shores. Streams Reflowing skips eight cave features to avoid placing them twice. | New chunks only |
| [When Dungeons Arise](https://modrinth.com/mod/when-dungeons-arise) | 2.1.68 | Heavenly Rider, Heavenly Challenger and Heavenly Conqueror airships stay intact when they generate high above streams. | New chunks only |
| [Fowl Play](https://modrinth.com/mod/fowlplay) | Unverified | Waterbirds can swim without drifting downstream. | Any chunk |
| Particular, Subtle Effects or Effective | Unverified | Choose one waterfall foam effect without duplicate particles, or turn foam off. | Client only |

Biome and tag mappings for the nine biome mods were checked with **Streams Reflowing pre388** on **NeoForge 21.1.268**. Alex’s Caves was tested separately on pre218. Use only builds and ports that support your loader and game version. Tags apply when data loads. Bank materials change only as new chunks generate. [Test setup](docs/BUILD.md#world-generation).

## Modpacks and support

Modpacks may include the unmodified add-on through Modrinth dependencies or official download links. [All Rights Reserved](LICENSE) · [Условия на русском](docs/LICENSE.ru.md)

The bandage icon is adapted from the Streams Reflowing logo with permission from nicejohn. The add-on’s ARR license excludes the icon and its use in the banner. The original artwork remains subject to the [Streams Reflowing license](https://modrinth.com/mod/streams-reflowing).

[Report a bug in English or Russian](https://github.com/KeinoxXX/streams-reflowing-banks-and-beyond/issues/new/choose). Include the versions of both mods and steps to reproduce the issue. Remove personal details from logs before sharing them.

[Changelog](CHANGELOG.md) · [SHA-256](SHA256SUMS) · [Build and test](docs/BUILD.md)
