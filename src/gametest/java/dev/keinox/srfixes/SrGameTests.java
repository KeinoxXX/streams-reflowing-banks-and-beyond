package dev.keinox.srfixes;

import dev.reflowing.api.v1.Reflowing;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;

@GameTestHolder(SrFixes.ID)
@PrefixGameTestTemplate(false)
public class SrGameTests {
    @GameTest(template = "test_empty")
    public static void serverRulesCodec(GameTestHelper h) { SessionTests.codec(h); }

    @GameTest(template = "test_empty")
    public static void sessionReconnect(GameTestHelper h) { SessionTests.reconnect(h); }

    @GameTest(template = "test_empty")
    public static void sessionSettings(GameTestHelper h) { SessionTests.settings(h); }

    @GameTest(template = "test_empty")
    public static void foam(GameTestHelper h) { FoamTests.check(h); }

    @GameTest(template = "test_empty", timeoutTicks = 600)
    public static void ships(GameTestHelper h) { TerrainTests.ships(h); }

    @GameTest(template = "test_empty", timeoutTicks = 600)
    public static void terrain(GameTestHelper h) { TerrainTests.terrain(h); }

    @GameTest(template = "test_empty")
    public static void runtimeVersions(GameTestHelper h) {
        var mods = ModList.get();
        if (Boolean.getBoolean("srfixes.standalone")) {
            var ids = mods.getMods().stream().map(mod -> mod.getModId()).collect(Collectors.toSet());
            h.assertTrue(ids.equals(Set.of("minecraft", "neoforge", "reflowing", "streamsreflowing", SrFixes.ID)),
                    "Unexpected standalone mod list " + ids);
        }
        for (String id : System.getProperty("srfixes.expectedMods", "").split(",")) {
            if (!id.isEmpty()) h.assertTrue(mods.isLoaded(id), "Missing test mod " + id);
        }
        var addon = mods.getModContainerById(SrFixes.ID).orElseThrow().getModInfo();
        String pre = System.getProperty("srfixes.streamsPre");
        String expected = "3.0.0-pre" + pre;
        for (String id : new String[]{"streamsreflowing", "reflowing"}) {
            var info = mods.getModContainerById(id).orElseThrow().getModInfo();
            h.assertTrue(expected.equals(info.getVersion().toString()), "Wrong runtime " + id + " " + info.getVersion());
            var range = addon.getDependencies().stream().filter(dep -> dep.getModId().equals(id))
                    .findFirst().orElseThrow().getVersionRange();
            for (int number = 217; number <= 389; number++) {
                var candidate = new DefaultArtifactVersion("3.0.0-pre" + number);
                h.assertTrue(range.containsVersion(candidate) == (number >= 218 && number <= 388),
                        "Incorrect " + id + " constraint at " + candidate);
            }
            h.assertFalse(range.containsVersion(new DefaultArtifactVersion("3.0.0")), "Unverified final release");
        }
        System.out.println("SRFIXES runtime=" + expected + " API=" + Reflowing.api().revision()
                + " versions=218..388 boundaries=217,389,final");
        h.succeed();
    }

    @GameTest(template = "test_empty")
    public static void settings(GameTestHelper h) {
        var api = Reflowing.api();
        String pre = System.getProperty("srfixes.streamsPre");
        h.assertTrue(Reflowing.REVISION == 18, "Compile against the pre388 API");
        int revision = switch (pre) {
            case "218" -> 14;
            case "339", "343" -> 15;
            case "358", "380" -> 16;
            case "383" -> 17;
            case "386", "388" -> 18;
            default -> throw new AssertionError("No API revision specified for pre" + pre);
        };
        h.assertTrue(api.revision() == revision, "Unexpected runtime API " + api.revision());
        h.assertTrue(api.settings().tabs().stream().filter(t -> SrFixes.ID.equals(t.id())).count() == 1,
                "Missing or duplicate Fixes tab");
        var rows = api.settings().rows();
        h.assertTrue(rows.stream().filter(r -> SrFixes.ID.equals(r.ownerId())).count() == 4, "Missing settings");
        h.succeed();
    }

    @GameTest(template = "test_empty")
    public static void fishing(GameTestHelper h) { FishingTests.retrieve(h); }

    @GameTest(template = "test_empty")
    public static void fishingControls(GameTestHelper h) { FishingTests.controls(h); }

    @GameTest(template = "test_empty")
    public static void biomeIntegration(GameTestHelper h) {
        boolean bop = ModList.get().isLoaded("biomesoplenty");
        h.assertTrue(bop == Boolean.getBoolean("srfixes.testBop"), "Wrong BOP configuration");
        var biomes = h.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        var blocks = h.getLevel().registryAccess().registryOrThrow(Registries.BLOCK);
        var floor = TagKey.create(Registries.BLOCK, ResourceLocation.parse("streamsreflowing:underwater_vegetation_floor"));
        h.assertTrue(blocks.wrapAsHolder(Blocks.GRAVEL).is(floor), "Base block tag was replaced");
        h.assertTrue(biomes.getHolder(ResourceLocation.parse("minecraft:snowy_plains")).orElseThrow()
                .is(TagKey.create(Registries.BIOME, ResourceLocation.parse("streamsreflowing:bank_groups/snowy"))),
                "Base biome tag was replaced");
        if (bop) {
            String[][] checks = {{"crag","rocky"}, {"jade_cliffs","rocky"}, {"tropics","jungle"},
                    {"old_growth_woodland","lush_lowland"}, {"origin_valley","lush_lowland"},
                    {"volcanic_plains","rocky"}, {"wintry_origin_valley","snowy"}, {"rocky_shrubland","rocky"}};
            for (var entry : checks) {
                var biome = biomes.getHolder(ResourceLocation.parse("biomesoplenty:" + entry[0])).orElseThrow();
                h.assertTrue(biome.is(TagKey.create(Registries.BIOME,
                        ResourceLocation.parse("streamsreflowing:bank_groups/" + entry[1]))), "Missing " + entry[0]);
            }
            var grass = TagKey.create(Registries.BIOME, ResourceLocation.parse("streamsreflowing:no_bank_grass"));
            for (String id : new String[]{"volcano","wasteland","wintry_origin_valley","origin_valley"}) {
                var biome = biomes.getHolder(ResourceLocation.parse("biomesoplenty:" + id)).orElseThrow();
                h.assertTrue(biome.is(grass) != id.equals("origin_valley"), "Wrong grass policy " + id);
            }
            for (String id : new String[]{"white_sand","orange_sand","black_sand","glowing_moss_block",
                    "mossy_black_sand","origin_grass_block","white_sandstone"}) {
                var block = blocks.getHolder(ResourceLocation.parse("biomesoplenty:" + id)).orElseThrow();
                h.assertTrue(block.is(floor) != id.equals("white_sandstone"), "Wrong underwater floor " + id);
            }
        }
        h.succeed();
    }

    @GameTest(template = "test_empty")
    public static void pools(GameTestHelper h) {
        var level = h.getLevel();
        var center = h.absolutePos(new BlockPos(5, 2, 5));
        Vec3 current = new Vec3(.49, 0, .87);
        for (int r : new int[]{0, 2, 3}) {
            for (int x = -r-1; x <= r+1; x++) {
                for (int z = -r-1; z <= r+1; z++) {
                    var pos = center.offset(x,0,z);
                    level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
                    boolean wall = Math.abs(x) > r || Math.abs(z) > r;
                    level.setBlockAndUpdate(pos, (wall ? Blocks.STONE : Blocks.WATER).defaultBlockState());
                }
            }
            h.assertTrue(EnclosedWater.filter(level, center, current).equals(r < 3 ? Vec3.ZERO : current), "Radius " + r);
            Vec3 down = new Vec3(0.5, -0.1, 0);
            h.assertTrue(EnclosedWater.filter(level, center, down).equals(down), "Changed vertical flow");
            var gap = center.east(r+1);
            if (r == 2) {
                for (int dx = -2; dx <= 2; dx++) {
                    for (int dz = -2; dz <= 2; dz++) {
                        h.assertTrue(EnclosedWater.filter(level, center.offset(dx, 0, dz), current).equals(Vec3.ZERO),
                                "5x5 basin failed at " + dx + ", " + dz);
                    }
                }
                var start = center.north(2).west(2);
                var opposite = center.south(2).east(2);
                level.setBlockAndUpdate(opposite.below(), Blocks.AIR.defaultBlockState());
                h.assertTrue(EnclosedWater.filter(level, start, current).equals(current), "Ignored missing far floor");
                level.setBlockAndUpdate(opposite.below(), Blocks.STONE.defaultBlockState());
                level.setBlockAndUpdate(opposite.above(), Blocks.WATER.defaultBlockState());
                h.assertTrue(EnclosedWater.filter(level, start, current).equals(current), "Ignored extra water layer");
                level.setBlockAndUpdate(opposite.above(), Blocks.AIR.defaultBlockState());
                h.assertTrue(EnclosedWater.filter(level, start, current).equals(Vec3.ZERO), "Stale depth check");

                // Add one source with walls on all three outer sides. Width alone disqualifies it.
                level.setBlockAndUpdate(gap.east(), Blocks.STONE.defaultBlockState());
                level.setBlockAndUpdate(gap, Blocks.WATER.defaultBlockState());
                h.assertTrue(EnclosedWater.filter(level, start, current).equals(current), "Accepted six-wide pool");
                level.setBlockAndUpdate(gap, Blocks.STONE.defaultBlockState());
                h.assertTrue(EnclosedWater.filter(level, start, current).equals(Vec3.ZERO), "Stale bounds after repair");

                // One full stair face closes the north side but the other three are open.
                level.setBlockAndUpdate(center, Blocks.STONE_STAIRS.defaultBlockState());
                h.assertTrue(EnclosedWater.filter(level, center.north(), current).equals(current),
                        "A single solid face sealed a second side");
                level.setBlockAndUpdate(center, Blocks.WATER.defaultBlockState());
            }
            level.setBlockAndUpdate(gap, Blocks.AIR.defaultBlockState());
            h.assertTrue(EnclosedWater.filter(level, center, current).equals(current), "Wall removal did not restore flow");
            level.setBlockAndUpdate(gap, Fluids.WATER.getFlowing(5,false).createLegacyBlock());
            h.assertTrue(EnclosedWater.filter(level, center, current).equals(current), "Changed vanilla flow");
        }
        h.succeed();
    }

    @GameTest(template = "test_empty")
    public static void chunkCorner(GameTestHelper h) {
        var level = h.getLevel();
        BlockPos origin = h.absolutePos(BlockPos.ZERO);
        // Isolated above the test structures, crossing two actual chunk boundaries.
        BlockPos center = new BlockPos((origin.getX() + 8) & ~15, 308, (origin.getZ() + 8) & ~15);
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                var cell = center.offset(x, 0, z);
                boolean wall = Math.abs(x) == 3 || Math.abs(z) == 3;
                level.setBlock(cell.below(), Blocks.STONE.defaultBlockState(), 2);
                level.setBlock(cell, (wall ? Blocks.STONE : Blocks.WATER).defaultBlockState(), 2);
            }
        }
        Vec3 flow = new Vec3(.8, 0, .6);
        for (int x : new int[]{-2, 2}) {
            for (int z : new int[]{-2, 2}) {
                var source = center.offset(x, 0, z);
                var floor = center.offset(-x, -1, -z);
                h.assertTrue(EnclosedWater.filter(level, source, flow).equals(Vec3.ZERO), "Cross-chunk pool leaked");
                level.setBlock(floor, Blocks.AIR.defaultBlockState(), 2);
                h.assertTrue(EnclosedWater.filter(level, source, flow).equals(flow), "Missed diagonal opening");
                level.setBlock(floor, Blocks.STONE.defaultBlockState(), 2);
            }
        }
        // Shift the 5x5 basin one block east. The west wall is in the
        // neighbouring chunk. The same local coordinate in the home chunk is wet.
        for (int z = -2; z <= 2; z++) {
            level.setBlock(center.offset(-2, 0, z), Blocks.STONE.defaultBlockState(), 2);
            level.setBlock(center.offset(3, 0, z), Blocks.WATER.defaultBlockState(), 2);
            level.setBlock(center.offset(4, 0, z), Blocks.STONE.defaultBlockState(), 2);
        }
        level.setBlock(center.east(14), Blocks.WATER.defaultBlockState(), 2);
        h.assertTrue(EnclosedWater.filter(level, center, flow) == Vec3.ZERO, "Read the wall from the wrong chunk");
        level.setBlock(center.west(2), Blocks.WATER.defaultBlockState(), 2);
        h.assertTrue(EnclosedWater.filter(level, center, flow) == flow, "Missed six sources across the chunk boundary");
        h.succeed();
    }
}
