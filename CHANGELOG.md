# Changelog

## [1.1.0 Beta](https://github.com/KeinoxXX/streams-reflowing-banks-and-beyond/releases/tag/v1.1.0) · Streams pre388 and new riverbanks

**Minecraft Java 1.21.1 · NeoForge 21.1.235+ (21.1.x) · Java 21**

### Streams Reflowing

- Added support for **pre380, pre383, pre386 and pre388**. The previously tested builds pre218, pre339, pre343 and pre358 remain supported.
- In worlds created with pre383 or later, Hydraulic waterfalls no longer cover volcanic shores and red sand banks with moss.

### Riverbanks and world generation

- Added support for **Terralith, Oh The Biomes We’ve Gone, River Redux, Climate Rivers, CliffTree and William Wythers’ Expanded Ecosphere**. Expanded coverage for Biomes O’ Plenty, Regions Unexplored and Nature’s Spirit. Both Hydraulic and Classic now use 11 bank styles across 60 biomes.
- Fixed a world generation crash with CliffTree 3.3 backport and VanillaBackport 1.2.2 by removing a duplicate sulfur spring entry in Sulfur Caves.
- Restored river tags for all three River Redux biomes and Tropical Forest River in Expanded Ecosphere.
- Extra vegetation passes now skip selected waterfalls, springs and vents.

### Performance and updating

Checking for enclosed pools takes less time in open and deep water. Some small or narrow pools take slightly longer to check.

[Streams Reflowing](https://modrinth.com/mod/streams-reflowing) is required. The accepted range is 3.0.0-pre218 through pre388. Only the eight builds listed above were tested.

Replace the add-on JAR on both client and server. Keep your settings. No new dependencies are required. Back up your world before updating Streams Reflowing. New banks appear only in newly generated chunks.

## [1.0.0 Beta](https://github.com/KeinoxXX/streams-reflowing-banks-and-beyond/releases/tag/v1.0.0) · First release

**Minecraft Java 1.21.1 · NeoForge 21.1.235+ (21.1.x) · Java 21**

- Adds six biome-specific riverbank styles for Hydraulic and Classic generation. Riverbank, cave and structure changes apply to new chunks only.
- Calms enclosed pools up to 5×5 blocks and lifts fishing catches clear of the current when there’s room above the water.
- Applies the server’s pool, fishing and airship settings while you’re connected. Local settings return when you leave. Waterfall foam stays under your control.

**Requires [Streams Reflowing](https://modrinth.com/mod/streams-reflowing)** 3.0.0-pre218 through pre358. Tested on pre218, pre339, pre343 and pre358. Other builds in the range are unverified.

Install both mods on the client and server. Keep only one copy of the add-on (`srfixes`).
