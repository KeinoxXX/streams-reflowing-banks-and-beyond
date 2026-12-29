# Building Streams Reflowing: Banks & Beyond

For the **1.0.0 Beta** release, use the [v1.0.0 source tree](https://github.com/KeinoxXX/streams-reflowing-banks-and-beyond/tree/v1.0.0). Run the commands below from the project root.

Use Java 21 and the included Gradle wrapper. On Windows, use `gradlew.bat` in place of `./gradlew`. The first run downloads the build dependencies.

```sh
./gradlew clean build
```

The installable file is `build/libs/streams-reflowing-banks-and-beyond-1.21.1-neoforge-1.0.0.jar`. Gradle checks the official downloads against the SHA-512 values in [mods.json](../mods.json). It compiles against Reflowing Core API 16 bundled with pre358. Production code uses only methods shared with API 14 and 15. Only the selected Streams Reflowing build runs in the game. Neither Streams nor Core is packaged in the add-on.

## Compatibility tests

Minecraft 1.21.1 runs on NeoForge 21.1.268 by default. Choose one of the pinned test builds with `-PstreamsPre`. The default is pre358.

| Streams Reflowing | Core API revision | Gradle option |
| --- | --- | --- |
| [3.0.0-pre218](https://modrinth.com/mod/streams-reflowing/version/qAtzf8W8) | 14 | `-PstreamsPre=218` |
| [3.0.0-pre339](https://modrinth.com/mod/streams-reflowing/version/hm5G9EGY) | 15 | `-PstreamsPre=339` |
| [3.0.0-pre343](https://modrinth.com/mod/streams-reflowing/version/Pr7Blh9T) | 15 | `-PstreamsPre=343` |
| [3.0.0-pre358](https://modrinth.com/mod/streams-reflowing/version/eeknEMlB) | 16 | `-PstreamsPre=358` |

```sh
for pre in 218 339 343 358
do
  ./gradlew runGameTestServer -PstreamsPre="$pre" || exit 1
  ./gradlew runGameTestServer -PstreamsPre="$pre" -Pterrain || exit 1
done
./gradlew clean build
```

Each build and terrain preset gets a separate directory under `run/`. Use disposable test worlds. The default suite checks that the only loaded mod IDs are `minecraft`, `neoforge`, `reflowing`, `streamsreflowing` and `srfixes`. It also checks both dependency ranges against each pre-release number from 218 through 358, and rejects pre217, pre359 and the final 3.0.0. Checking a version number does not simulate running a particular binary.

The flat suite covers settings, session rules, fishing, pool boundaries, unloaded chunks, particle filtering and optional data with no partner mods present. The bank test checks both style formats for explicit biome ID collisions between Streams and the six pairs of add-on styles. It skips biome tags and default rules. The terrain suite also finds moving water in an actual stream, closes a basin, measures item drift and opens the basin again. The Gradle run fails if the server log does not confirm a passing suite.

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
| macOS | `shasum -a 256 build/libs/streams-reflowing-banks-and-beyond-1.21.1-neoforge-1.0.0.jar` |
| Linux | `sha256sum build/libs/streams-reflowing-banks-and-beyond-1.21.1-neoforge-1.0.0.jar` |
| Windows PowerShell | `Get-FileHash build/libs/streams-reflowing-banks-and-beyond-1.21.1-neoforge-1.0.0.jar -Algorithm SHA256` |
