# Building Streams Reflowing: Banks & Beyond

This source tree builds **1.1.0 Beta**. For 1.0.0 Beta use the [v1.0.0 tag](https://github.com/KeinoxXX/streams-reflowing-banks-and-beyond/tree/v1.0.0). Run the commands below from the project root.

Use Java 21 and the included Gradle wrapper. On Windows, use `gradlew.bat` in place of `./gradlew`. The first run downloads the build dependencies.

```sh
./gradlew clean build
```

The installable file is `build/libs/streams-reflowing-banks-and-beyond-1.21.1-neoforge-1.1.0.jar`. Gradle checks the official downloads against the SHA-512 values in [mods.json](../mods.json). It compiles against Reflowing Core API 18 bundled with pre388. Production code uses only methods shared by API revisions 14 through 18. Only the selected Streams Reflowing build runs in the game. Neither Streams nor Core is packaged in the add-on.

## Compatibility tests

Minecraft 1.21.1 runs on NeoForge 21.1.268 by default. Choose one of the pinned test builds with `-PstreamsPre`. The default is pre388.

| Streams Reflowing | Core API revision | Gradle option |
| --- | --- | --- |
| [3.0.0-pre218](https://modrinth.com/mod/streams-reflowing/version/qAtzf8W8) | 14 | `-PstreamsPre=218` |
| [3.0.0-pre339](https://modrinth.com/mod/streams-reflowing/version/hm5G9EGY) | 15 | `-PstreamsPre=339` |
| [3.0.0-pre343](https://modrinth.com/mod/streams-reflowing/version/Pr7Blh9T) | 15 | `-PstreamsPre=343` |
| [3.0.0-pre358](https://modrinth.com/mod/streams-reflowing/version/eeknEMlB) | 16 | `-PstreamsPre=358` |
| [3.0.0-pre380](https://modrinth.com/mod/streams-reflowing/version/eBfUWuwL) | 16 | `-PstreamsPre=380` |
| [3.0.0-pre383](https://modrinth.com/mod/streams-reflowing/version/Haj95a0H) | 17 | `-PstreamsPre=383` |
| [3.0.0-pre386](https://modrinth.com/mod/streams-reflowing/version/d3oTsZwh) | 18 | `-PstreamsPre=386` |
| [3.0.0-pre388](https://modrinth.com/mod/streams-reflowing/version/VzSxEboM) | 18 | `-PstreamsPre=388` |

```sh
for pre in 218 339 343 358 380 383 386 388
do
  ./gradlew runGameTestServer -PstreamsPre="$pre" || exit 1
  ./gradlew runGameTestServer -PstreamsPre="$pre" -Pterrain || exit 1
done
./gradlew clean build
```

Each build and terrain preset gets a separate directory under `run/`. Use disposable test worlds. The default suite checks that the only loaded mod IDs are `minecraft`, `neoforge`, `reflowing`, `streamsreflowing` and `srfixes`. It also checks both dependency ranges against each pre-release number from 218 through 388, and rejects pre217, pre389 and the final 3.0.0. Checking a version number does not simulate running a particular binary.

The flat suite covers settings, session rules, fishing, pool boundaries, unloaded chunks, particle filtering and optional data with no partner mods present. The bank test checks both style formats for explicit biome ID collisions between Streams and the eleven pairs of add-on styles. It skips biome tags and default rules. The test reads the registered styles through the active Streams codecs. It checks that pre383 and later honor the spray overrides for red sand and volcanic banks and older versions ignore the new field. The terrain suite also finds moving water in an actual stream, closes a basin, measures item drift and opens the basin again. The Gradle run fails if the server log does not confirm a passing suite.

## World generation

The optional [test profiles](../worldgen-tests.json) select SHA-512 pinned fixtures from [mods.json](../mods.json). Only the requested profiles and their dependencies run. None are packaged inside the add-on. Add `-Pterrain` to check a disposable Overworld with seed 0. Remove it for the faster registry and tag checks on flat terrain.

```sh
./gradlew runGameTestServer -Pworldgen=redux -Pterrain
./gradlew runGameTestServer -Pworldgen=tectonic,bop -Pterrain
./gradlew runGameTestServer -Pworldgen=tectonic,terralith -Pterrain
./gradlew runGameTestServer -Pworldgen=regions,nature -Pterrain
./gradlew runGameTestServer -Pworldgen=wythers -Pterrain
./gradlew runGameTestServer -Pworldgen=clifftree -Pterrain
./gradlew runGameTestServer -Pworldgen=backport
./gradlew runGameTestServer -Pworldgen=yungs,structures
./gradlew runGameTestServer -Pworldgen=wda -PstreamsPre=218 -Pterrain
```

The tests verify loaded mod IDs and query both style registries. They check all explicit biome IDs against installed mods, river and vegetation tags, and the river and flow generation features. The River Redux terrain test compares climate samples with actual generated chunks and checks for water. The standard mod-free run also verifies that optional IDs remain absent. Never point these tests at a player's save.

GameTest selects the flat preset directly. In terrain tests this preset points to the normal Overworld noise generator. Expanded Ecosphere supplies its climate map in a dimension file. The standalone `wythers` terrain profile reads that dimension from the pinned mod at test time. Its data stays out of the add-on. A loaded mod does not prove that a custom world preset or every possible biome combination was exercised.

With CliffTree 3.3 backport and VanillaBackport 1.2.2, the cave test runs Minecraft's feature sorter on Sulfur Caves. It checks that the original spring still precedes the deposits, and that both the pool and stream are present. The `backport` profile loads VanillaBackport on its own and verifies that the modifier stays inactive. The regular terrain test also generates actual chunks, which catches ordering problems across biomes.

For Structory Towers use the pinned [1.0.15 build for 1.21.x](https://modrinth.com/mod/structory-towers/version/lefqbuOP). In our pre388 control run without Banks & Beyond, NeoForge 21.1.268 rejected the 26.2 build of 1.0.17 before loading mods because its metadata lacked `modLoader`.

## Multiplayer verification

1. Use separate client and dedicated server game directories, each with the same Streams build and add-on JAR. Bind the test server to loopback.
2. In `srfixes-common.toml`, set the client values for `fishing`, `enclosedPools`, `airships` and `foam` to `false, true, false, false`. Set the server values to `true, false, true, true`.
3. Connect. The first three values follow the server. Foam stays off.
4. Change the server values to `false, true, true, true`, wait for NeoForge to reload the TOML, then restore the first server values. Run `reload` from the server console.
5. Disconnect. Confirm that the client uses its original values again. Compare the hashes of the client's `srfixes-common.toml`, `reflowing.properties` and `reflowing-client.properties` before joining and after disconnecting.

## Verify the JAR

Compare the JAR’s SHA-256 digest with [SHA256SUMS](../SHA256SUMS). From the project root, run the command for your system.

| System | Command |
| --- | --- |
| macOS | `shasum -a 256 build/libs/streams-reflowing-banks-and-beyond-1.21.1-neoforge-1.1.0.jar` |
| Linux | `sha256sum build/libs/streams-reflowing-banks-and-beyond-1.21.1-neoforge-1.1.0.jar` |
| Windows PowerShell | `Get-FileHash build/libs/streams-reflowing-banks-and-beyond-1.21.1-neoforge-1.1.0.jar -Algorithm SHA256` |
