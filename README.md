<div align="center">
  <h1><img src="docs/banner.svg" width="100%" alt="Streams Reflowing: Banks &amp; Beyond"></h1>
  <p><strong>Minecraft Java 1.21.1 &nbsp; · &nbsp; NeoForge 21.1.235+ (21.1.x) &nbsp; · &nbsp; Java 21</strong></p>
  <p><strong><a href="https://github.com/KeinoxXX/streams-reflowing-banks-and-beyond/releases/download/v1.0.0/streams-reflowing-banks-and-beyond-1.21.1-neoforge-1.0.0.jar">↓ Download 1.0.0 Beta (.jar)</a> &nbsp; · &nbsp; Requires <a href="https://modrinth.com/mod/streams-reflowing/versions">Streams Reflowing</a></strong><br>
  Declared Streams Reflowing range <strong>3.0.0-pre218 – 3.0.0-pre358</strong> (inclusive)</p>
  <p>Tested in game &nbsp; <a href="https://modrinth.com/mod/streams-reflowing/version/qAtzf8W8">pre218</a> · <a href="https://modrinth.com/mod/streams-reflowing/version/hm5G9EGY">pre339</a> · <a href="https://modrinth.com/mod/streams-reflowing/version/Pr7Blh9T">pre343</a> · <a href="https://modrinth.com/mod/streams-reflowing/version/eeknEMlB">pre358</a><br>
  Other builds in this range are unverified.</p>
  <p><a href="https://github.com/KeinoxXX/streams-reflowing-banks-and-beyond/releases">All releases</a> &nbsp; · &nbsp; <a href="https://modrinth.com/mod/streams-reflowing-banks-and-beyond">Modrinth</a> &nbsp; · &nbsp; <a href="https://github.com/KeinoxXX/streams-reflowing-banks-and-beyond/issues/new/choose">Report a bug</a> &nbsp; · &nbsp; <a href="README.ru.md">Русский</a></p>
</div>

**Streams Reflowing: Banks & Beyond** adds six riverbank styles for selected modded biomes. It also calms enclosed pools and lifts fishing catches out of the current. This is an unofficial add-on for [Streams Reflowing](https://modrinth.com/mod/streams-reflowing) by nicejohn.

[Installation](#installation-and-settings) · [Gameplay](#gameplay) · [Before and after](#pool-comparison) · [Compatibility](#mod-compatibility) · [Support](#modpacks-and-support)

## Installation and settings

1. Use Minecraft Java 1.21.1 with Java 21 and NeoForge 21.1.235 or newer in the 21.1 series.
2. Put **Banks & Beyond** and **one tested build of Streams Reflowing** in your `mods` folder. Streams Reflowing includes Reflowing Core.
3. For multiplayer, install the same versions of both mods on the server and on each client.
4. Open **Reflowing → Fixes** to adjust each fix. If you use a Flow Wand to create currents in small pools, turn off **Still water in enclosed pools**.

If you already have a JAR with the mod ID `srfixes`, replace it and keep your settings. Back up your world before updating the generator.

## Gameplay

- **Riverbanks.** In Hydraulic and Classic modes, streams use one of six bank styles to match the surrounding biome.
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
| Biomes O’ Plenty | 21.1.0.14 | Basalt and blackstone line volcanic streams. Underwater plants can grow on more types of sand. | New chunks only |
| Regions Unexplored | 0.6.3 | Streams have pale banks in Chalk Cliffs, gravel at Gravel Beach and muddy shores in wetlands. Calcite pools no longer generate twice. | New chunks only |
| Nature’s Spirit | 2.4.3 | Pink Sandy River and Red Sandy River keep their distinctive sand along the water’s edge. | New chunks only |
| YUNG’s Cave Biomes | 3.1.1 | Frosted Caves and Lost Caves keep their own shoreline plants and decorations. | New chunks only |
| Alex’s Caves | 2.0.10 | Four cave biomes keep their own shores. Streams Reflowing skips eight cave features to avoid placing them twice. | New chunks only |
| When Dungeons Arise | 2.1.68 | Heavenly Rider, Heavenly Challenger and Heavenly Conqueror airships stay intact when they generate high above streams. | New chunks only |
| Fowl Play | Unverified | Waterbirds can swim without drifting downstream. | Any chunk |
| Particular, Subtle Effects or Effective | Unverified | Choose one waterfall foam effect without duplicate particles, or turn foam off. | Client only |

These version numbers come from development tests on a server running **Streams Reflowing pre218** and **NeoForge 21.1.268**. The [1.0.0 Beta test suite](docs/BUILD.md#compatibility-tests) runs without optional mods. “Unverified” means no specific version has been confirmed.

## Modpacks and support

Modpacks may include the unmodified add-on through Modrinth dependencies or official download links. [All Rights Reserved](LICENSE) · [Условия на русском](docs/LICENSE.ru.md)

The bandage icon is adapted from the Streams Reflowing logo with permission from nicejohn. The add-on’s ARR license excludes the icon and its use in the banner. The original artwork remains subject to the [Streams Reflowing license](https://modrinth.com/mod/streams-reflowing).

[Report a bug in English or Russian](https://github.com/KeinoxXX/streams-reflowing-banks-and-beyond/issues/new/choose). Include the versions of both mods and steps to reproduce the issue. Remove personal details from logs before sharing them.

[Changelog](CHANGELOG.md) · [SHA-256](SHA256SUMS) · [Build and test](docs/BUILD.md)
