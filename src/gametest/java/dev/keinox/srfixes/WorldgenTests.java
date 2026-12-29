package dev.keinox.srfixes;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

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
        h.assertFalse(tagged(blocks, "underwater_vegetation_floor", "minecraft", "glass"), "Glass became soil");
        h.assertFalse(tagged(biomes, "no_bank_grass", "minecraft", "plains"), "Blocked plains grass");
        var resources = h.getLevel().getServer().getResourceManager();
        Set<String> targets = new HashSet<>();
        for (String style : new String[]{"chalk_cliffs", "gravel_beach", "pink_sand", "red_sand",
                "silt_marsh", "volcanic_shore"}) {
            Set<String> hydraulic = new HashSet<>();
            for (String kind : new String[]{"hydraulic_bank", "bank_style"}) {
                var file = id(SrFixes.ID, "streamsreflowing/" + kind + "/" + style + ".json");
                try (var reader = resources.getResourceOrThrow(file).openAsReader()) {
                    var json = JsonParser.parseReader(reader).getAsJsonObject();
                    Set<String> here = new HashSet<>();
                    for (var entry : json.getAsJsonArray("biomes")) {
                        var biome = ResourceLocation.parse(entry.getAsString());
                        boolean expected = switch (biome.getNamespace()) {
                            case RU -> regions;
                            case NS -> nature;
                            case "biomesoplenty" -> Boolean.getBoolean("srfixes.testBop");
                            default -> throw new AssertionError("Unexpected target " + biome);
                        };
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
        h.assertTrue(targets.size() == 14, "Unexpected bank coverage: " + targets);
        // A new built-in style targeting the same biome ID can silently change style priority.
        // Tag and fallback matches are intentional. Only check explicit biome IDs.
        if (Boolean.getBoolean("srfixes.standalone")) {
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
        System.out.println("SRFIXES banks=6 pairs, targets=" + targets.size() + " regions=" + regions + " nature=" + nature);
        h.succeed();
    }

    @GameTest(template = "test_empty")
    public static void caves(GameTestHelper h) {
        var registry = h.getLevel().registryAccess();
        var biomes = registry.registryOrThrow(Registries.BIOME);
        boolean caves = Boolean.getBoolean("srfixes.profile");
        h.assertTrue(caves == biomes.containsKey(id("alexscaves", "toxic_caves")), "Wrong Alex's Caves config");
        h.assertTrue(caves == biomes.containsKey(id("yungscavebiomes", "lost_caves")), "Wrong YUNG's config");
        if (caves) {
            for (String tag : new String[]{"no_bank_grass", "no_underwater_flora"}) {
                require(h, biomes, tag, "yungscavebiomes", "frosted_caves", "lost_caves");
                require(h, biomes, tag, "alexscaves", "toxic_caves", "magnetic_caves", "forlorn_hollows", "candy_cavity");
            }
            require(h, registry.registryOrThrow(Registries.PLACED_FEATURE), "biome_boost_excluded",
                    "alexscaves", "pewen_tree", "ancient_tree", "giant_ancient_tree", "candy_cane",
                    "spilled_ice_cream_cone", "tesla_bulb", "tube_worm", "mussel");
            for (String id : new String[]{"primordial_caves", "abyssal_chasm"}) {
                h.assertFalse(tagged(biomes, "no_underwater_flora", "alexscaves", id), "Aquatic plants lost in " + id);
            }
            System.out.println("SRFIXES protected cave biomes=6 excluded cave features=8");
        }
        h.assertFalse(tagged(biomes, "no_underwater_flora", "minecraft", "lush_caves"), "Lush caves changed");
        h.succeed();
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
