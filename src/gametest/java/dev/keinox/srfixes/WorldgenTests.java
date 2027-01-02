package dev.keinox.srfixes;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import dev.reflowing.api.v1.Reflowing;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.FeatureSorter;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.registries.DataPackRegistriesHooks;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@GameTestHolder(SrFixes.ID)
@PrefixGameTestTemplate(false)
public final class WorldgenTests {
    private static final String RU = "regions_unexplored";
    private static final String NS = "natures_spirit";

    @GameTest(template = "test_empty")
    public static void banks(GameTestHelper h) throws IOException {
        var registry = h.getLevel().registryAccess();
        var biomes = registry.registryOrThrow(Registries.BIOME);
        var blocks = registry.registryOrThrow(Registries.BLOCK);
        var placed = registry.registryOrThrow(Registries.PLACED_FEATURE);
        boolean regions = Boolean.getBoolean("srfixes.testRegions");
        boolean nature = Boolean.getBoolean("srfixes.testNature");
        h.assertTrue(regions == biomes.containsKey(id(RU, "chalk_cliffs")), "Wrong Regions configuration");
        h.assertTrue(nature == biomes.containsKey(id(NS, "white_cliffs")), "Wrong Nature configuration");

        if (regions) {
            require(h, blocks, "underwater_vegetation_floor", RU, "peat_dirt", "peat_mud", "peat_coarse_dirt",
                    "silt_coarse_dirt", "silt_dirt", "silt_mud");
            require(h, biomes, "no_bank_grass", RU, "gravel_beach", "icy_heights", "frozen_tundra");
            require(h, placed, "biome_boost_excluded", RU, "special/calcite_pool");
        }
        if (nature) {
            require(h, blocks, "underwater_vegetation_floor", NS, "pink_sand", "sandy_soil");
            require(h, biomes, "no_bank_grass", NS, "pink_sandy_river", "red_sandy_river", "sandy_river",
                    "dunes_river", "scorched_dunes");
        }
        if (ModList.get().isLoaded("biomeswevegone")) {
            require(h, blocks, "underwater_vegetation_floor", "biomeswevegone", "pink_sand", "blue_sand",
                    "white_sand", "purple_sand", "black_sand", "sandy_dirt", "peat", "pale_mud");
            require(h, biomes, "no_bank_grass", "biomeswevegone", "dacite_shore", "rainbow_beach", "basalt_barrera");
        }
        if (ModList.get().isLoaded("terralith")) {
            require(h, placed, "biome_boost_excluded", "terralith", "skylands/waterfall", "skylands/spring/lake", "yosemite/waterfall");
        }
        if (ModList.get().isLoaded("biomesoplenty")) {
            require(h, placed, "biome_boost_excluded", "biomesoplenty", "hot_spring_vents");
            require(h, biomes, "no_bank_grass", "biomesoplenty", "gravel_beach");
        }
        if (regions) require(h, placed, "biome_boost_excluded", RU, "patch/ash_vents_inferno");
        h.assertFalse(tagged(blocks, "underwater_vegetation_floor", "minecraft", "glass"), "Glass became soil");
        h.assertFalse(tagged(biomes, "no_bank_grass", "minecraft", "plains"), "Blocked plains grass");
        var resources = h.getLevel().getServer().getResourceManager();
        Set<String> targets = new HashSet<>();
        for (String style : new String[]{"chalk_cliffs", "gravel_beach", "pink_sand", "red_sand",
                "silt_marsh", "volcanic_shore", "sandy_channel", "native_shore", "basalt_shore",
                "granite_shore", "diorite_shore"}) {
            Set<String> hydraulic = new HashSet<>();
            for (String kind : new String[]{"hydraulic_bank", "bank_style"}) {
                var data = DataPackRegistriesHooks.getDataPackRegistries().stream()
                        .filter(d -> d.key().location().equals(id("streamsreflowing", kind))).findFirst().orElseThrow();
                var loaded = loadedStyle(registry, data, id(SrFixes.ID, style));
                var file = id(SrFixes.ID, "streamsreflowing/" + kind + "/" + style + ".json");
                try (var reader = resources.getResourceOrThrow(file).openAsReader()) {
                    var json = JsonParser.parseReader(reader).getAsJsonObject();
                    // Since pre383, Hydraulic may replace the ground near waterfalls with moss.
                    // Keep the dry and volcanic banks free of it, and let other styles follow climate.
                    boolean dry = style.equals("red_sand") || style.equals("volcanic_shore");
                    if (kind.equals("hydraulic_bank") && dry) {
                        var spray = json.getAsJsonObject("spray");
                        h.assertTrue(spray != null && spray.get("amount").getAsDouble() == 0,
                                "Unexpected waterfall spray in " + file);
                        if (Reflowing.api().revision() >= 17) {
                            h.assertTrue(loaded.getAsJsonObject("spray").get("amount").getAsDouble() == 0,
                                    "Streams ignored the spray override in " + file);
                        } else {
                            h.assertFalse(loaded.has("spray"), "Unexpected legacy spray data in " + file);
                        }
                    } else {
                        h.assertFalse(json.has("spray"), "Unexpected spray override in " + file);
                    }
                    Set<String> here = new HashSet<>();
                    for (var entry : json.getAsJsonArray("biomes")) {
                        var biome = ResourceLocation.parse(entry.getAsString());
                        String owner = biome.getNamespace().equals("wythers") ? "expanded_ecosphere" : biome.getNamespace();
                        boolean expected = ModList.get().isLoaded(owner);
                        h.assertTrue(biomes.containsKey(biome) == expected, "Missing or unexpected biome " + biome);
                        h.assertTrue(here.add(biome.toString()), "Duplicate " + biome);
                    }
                    if (kind.equals("hydraulic_bank")) {
                        hydraulic.addAll(here);
                        for (String biome : here) h.assertTrue(targets.add(biome), "Styles overlap at " + biome);
                    } else {
                        h.assertTrue(here.equals(hydraulic), "Classic style differs for " + style);
                    }
                }
            }
        }
        h.assertTrue(targets.size() == 60, "Unexpected bank coverage: " + targets);
        // A new built-in style targeting the same biome ID can silently change style priority.
        // Tag and fallback matches are intentional. Only check explicit biome IDs.
        if (!Boolean.getBoolean("srfixes.profile")) {
            for (String kind : new String[]{"hydraulic_bank", "bank_style"}) {
                var builtins = resources.listResources("streamsreflowing/" + kind,
                        file -> file.getNamespace().equals("streamsreflowing") && file.getPath().endsWith(".json"));
                h.assertFalse(builtins.isEmpty(), "No built-in " + kind + " styles");
                int direct = 0;
                for (var entry : builtins.entrySet()) {
                    try (var reader = entry.getValue().openAsReader()) {
                        var values = JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("biomes");
                        if (values == null) continue;
                        for (var value : values) {
                            String biome = value.getAsString();
                            if (biome.startsWith("#")) continue;
                            direct++;
                            h.assertFalse(targets.contains(biome), "Duplicate bank target " + biome + " in " + entry.getKey());
                        }
                    }
                }
                h.assertTrue(direct > 0, "No explicit biome IDs in " + kind);
                System.out.println("SRFIXES " + kind + " builtins=" + builtins.size() + " direct=" + direct + " overlaps=0");
            }
        }
        System.out.println("SRFIXES banks=11 pairs, targets=" + targets.size() + " regions=" + regions + " nature=" + nature);
        h.succeed();
    }

    @GameTest(template = "test_empty")
    public static void caves(GameTestHelper h) {
        var registry = h.getLevel().registryAccess();
        var biomes = registry.registryOrThrow(Registries.BIOME);
        boolean cliff = ModList.get().isLoaded("clifftree") && ModList.get().isLoaded("vanillabackport");
        var modifiers = registry.registryOrThrow(NeoForgeRegistries.Keys.BIOME_MODIFIERS);
        h.assertTrue(modifiers.containsKey(CliffTreeSprings.ID) == cliff, "Wrong sulfur spring modifier state");
        if (cliff) {
            var sulfur = biomes.getHolder(id("minecraft", "sulfur_caves")).orElseThrow();
            var lakes = sulfur.value().getGenerationSettings().features().get(GenerationStep.Decoration.LAKES.ordinal());
            var ids = lakes.stream().map(f -> f.unwrapKey().orElseThrow().location().toString()).toList();
            var spring = "minecraft:rooted_sulfur_spring";
            h.assertTrue(java.util.Collections.frequency(ids, spring) == 1, "Expected one sulfur spring " + ids);
            h.assertTrue(ids.indexOf(spring) < ids.indexOf("clifftree:sulfur_stone_noise")
                    && ids.contains("clifftree:sulfur_deepslate_noise") && ids.contains("minecraft:sulfur_pool")
                    && ids.contains("streamsreflowing:river"), "Changed sulfur features " + ids);
            FeatureSorter.buildFeaturesPerStep(java.util.List.of(sulfur), b -> b.value().getGenerationSettings().features(), true);
            System.out.println("SRFIXES sulfur order=" + ids);
        }
        boolean caves = ModList.get().isLoaded("alexscaves");
        boolean yung = ModList.get().isLoaded("yungscavebiomes");
        h.assertTrue(caves == biomes.containsKey(id("alexscaves", "toxic_caves")), "Wrong Alex's Caves config");
        h.assertTrue(yung == biomes.containsKey(id("yungscavebiomes", "lost_caves")), "Wrong YUNG's config");
        if (yung) {
            for (String tag : new String[]{"no_bank_grass", "no_underwater_flora"}) {
                require(h, biomes, tag, "yungscavebiomes", "frosted_caves", "lost_caves");
            }
        }
        if (caves) {
            for (String tag : new String[]{"no_bank_grass", "no_underwater_flora"}) {
                require(h, biomes, tag, "alexscaves", "toxic_caves", "magnetic_caves", "forlorn_hollows", "candy_cavity");
            }
            require(h, registry.registryOrThrow(Registries.PLACED_FEATURE), "biome_boost_excluded",
                    "alexscaves", "pewen_tree", "ancient_tree", "giant_ancient_tree", "candy_cane",
                    "spilled_ice_cream_cone", "tesla_bulb", "tube_worm", "mussel");
            for (String id : new String[]{"primordial_caves", "abyssal_chasm"}) {
                h.assertFalse(tagged(biomes, "no_underwater_flora", "alexscaves", id), "Aquatic plants lost in " + id);
            }
            System.out.println("SRFIXES Alex cave biomes=4 excluded cave features=8");
        }
        h.assertFalse(tagged(biomes, "no_underwater_flora", "minecraft", "lush_caves"), "Lush caves changed");
        h.succeed();
    }

    @GameTest(template = "test_empty")
    public static void riverTags(GameTestHelper h) {
        var biomes = h.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        var vanilla = TagKey.create(Registries.BIOME, id("minecraft", "is_river"));
        var common = TagKey.create(Registries.BIOME, id("c", "is_river"));
        var stream = TagKey.create(Registries.BIOME, id("streamsreflowing", "stream_biomes"));
        h.assertFalse(biomes.getHolder(id("minecraft", "plains")).orElseThrow().is(vanilla), "Tagged plains as river");
        for (String name : new String[]{"minecraft:river", "minecraft:frozen_river", "riverredux:gravelly_river",
                "riverredux:sandy_river", "riverredux:tropical_river", "wythers:tropical_forest_river"}) {
            var key = ResourceLocation.parse(name);
            var entry = biomes.getHolder(key);
            boolean installed = switch (key.getNamespace()) {
                case "minecraft" -> true;
                case "wythers" -> ModList.get().isLoaded("expanded_ecosphere");
                default -> ModList.get().isLoaded("riverredux");
            };
            h.assertTrue(entry.isPresent() == installed, "Unexpected river registration " + name);
            if (!installed) continue;
            var holder = entry.orElseThrow();
            h.assertTrue(holder.is(vanilla) && holder.is(common) && holder.is(stream), "Missing river tag for " + name);
            Set<String> features = new HashSet<>();
            for (var step : holder.value().getGenerationSettings().features()) {
                for (var feature : step) feature.unwrapKey().ifPresent(k -> {
                    if (k.location().getNamespace().equals("streamsreflowing")) features.add(k.location().getPath());
                });
            }
            System.out.println("SRFIXES river=" + name + " tags=3 features=" + features);
            h.assertTrue(features.contains("river") && features.contains("river_flow"), "Missing generation in " + name);
        }
        h.succeed();
    }

    // Use the active Streams codec, including on versions that predate waterfall spray.
    private static <T> JsonObject loadedStyle(RegistryAccess registries, RegistryDataLoader.RegistryData<T> data,
                                              ResourceLocation name) {
        T style = registries.registryOrThrow(data.key()).getOptional(name).orElseThrow();
        return data.elementCodec().encodeStart(JsonOps.INSTANCE, style).getOrThrow().getAsJsonObject();
    }

    private static ResourceLocation id(String namespace, String name) {
        return ResourceLocation.fromNamespaceAndPath(namespace, name);
    }

    private static <T> boolean tagged(Registry<T> registry, String tag, String mod, String entry) {
        return registry.getHolder(id(mod, entry)).orElseThrow().is(TagKey.create(registry.key(), id("streamsreflowing", tag)));
    }

    private static <T> void require(GameTestHelper h, Registry<T> registry, String tag, String mod, String... entries) {
        for (String entry : entries) h.assertTrue(tagged(registry, tag, mod, entry), "Missing " + mod + ":" + entry + " in " + tag);
    }
}
