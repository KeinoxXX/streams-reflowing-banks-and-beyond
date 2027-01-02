package dev.keinox.srfixes;

import dev.reflowing.api.v1.Reflowing;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.fml.ModList;

final class TerrainTests {
    private TerrainTests() {}

    static void ships(GameTestHelper h) {
        if (Boolean.getBoolean("srfixes.standalone")) {
            var structures = h.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE);
            var tag = TagKey.create(Registries.STRUCTURE, ResourceLocation.parse("srfixes:airships"));
            var ships = structures.getTag(tag).orElse(null);
            h.assertTrue(ships == null || ships.size() == 0, "A vanilla structure was tagged as an airship");
        }
        for (String ship : new String[]{"heavenly_rider", "heavenly_challenger", "heavenly_conqueror"}) {
            checkShip(h, ship);
        }
        h.succeed();
    }

    private static void checkShip(GameTestHelper h, String id) {
        var level = h.getLevel();
        var structures = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        var holder = structures.getHolder(ResourceLocation.parse("dungeons_arise:" + id));
        h.assertTrue(holder.isPresent() == Boolean.getBoolean("srfixes.testWda"), "Unexpected WDA state");
        if (holder.isEmpty()) {
            return;
        }
        h.assertTrue(holder.get().is(TagKey.create(Registries.STRUCTURE, ResourceLocation.parse("srfixes:airships"))),
                "Airship tag not bound");
        Structure ship = holder.get().value();
        var source = level.getChunkSource();
        var generator = source.getGenerator();
        var manager = level.getStructureManager();
        var registry = level.registryAccess();
        int tested = 0, lost = 0;
        // The test world has seed 0. Use a fixed set of candidates and allow every biome
        // so we compare exactly the same jigsaw templates with and without the fix.
        for (int i = -6; i <= 6; i++) {
            for (int j = -6; j <= 6; j++) {
                var pos = new ChunkPos(i * 2, j * 2);
                var ctx = new Structure.GenerationContext(registry, generator, generator.getBiomeSource(),
                        source.randomState(), manager, level.getSeed(), pos, level, biome -> true);
                var stub = ship.findValidGenerationPoint(ctx);
                if (stub.isEmpty()) continue;
                var expected = stub.get().getPiecesBuilder().build();
                if (expected.isEmpty()) continue;
                int count = expected.pieces().size();
                try {
                    SrFixes.AIRSHIPS.set(false);
                    var before = ship.generate(registry, generator, generator.getBiomeSource(), source.randomState(),
                            manager, level.getSeed(), pos, 0, level, biome -> true);
                    if (before.getPieces().size() < count) lost++;
                } finally {
                    SrFixes.AIRSHIPS.set(true);
                }
                var after = ship.generate(registry, generator, generator.getBiomeSource(), source.randomState(),
                        manager, level.getSeed(), pos, 0, level, biome -> true);
                h.assertTrue(after.getPieces().size() == count, "Truncated ship at " + pos);
                tested++;
            }
        }
        System.out.println("SRFIXES ship=" + id + " tested=" + tested + " cut before=" + lost + " cut after=0");
        h.assertTrue(tested > 0, "No valid airship");
    }

    static void terrain(GameTestHelper h) {
        var level = h.getLevel();
        var gen = level.getChunkSource().getGenerator();
        boolean normal = gen instanceof NoiseBasedChunkGenerator;
        h.assertTrue(Boolean.getBoolean("srfixes.terrain") == normal, "Wrong test preset");
        if (!normal) {
            h.succeed();
            return;
        }
        if (Boolean.getBoolean("srfixes.testBop")) {
            verifyTerrain(h, "biomesoplenty", Set.of("volcanic_plains", "volcano"));
        }
        if (Boolean.getBoolean("srfixes.testRegions")) {
            verifyTerrain(h, "regions_unexplored", Set.of("gravel_beach", "bayou", "fen", "old_growth_bayou",
                    "chalk_cliffs", "muddy_river"));
        }
        if (Boolean.getBoolean("srfixes.testNature")) {
            verifyTerrain(h, "natures_spirit", Set.of("white_cliffs", "bamboo_wetlands", "marsh",
                    "red_sandy_river", "red_beach", "pink_sandy_river"));
        }
        var mods = ModList.get();
        if (mods.isLoaded("riverredux")) verifyRedux(h);
        if (mods.isLoaded("climaterivers")) {
            verifyTerrain(h, "climaterivers", Set.of("cold_river", "warm_river", "lukewarm_river"));
        }
        if (mods.isLoaded("terralith")) {
            verifyTerrain(h, "terralith", Set.of("gravel_beach", "basalt_cliffs", "granite_cliffs", "warm_river", "white_cliffs"));
        }
        if (mods.isLoaded("biomeswevegone")) {
            verifyTerrain(h, "biomeswevegone", Set.of("dacite_shore", "rainbow_beach", "basalt_barrera", "pale_bog"));
        }
        if (mods.isLoaded("clifftree")) {
            verifyTerrain(h, "clifftree", Set.of("granite_shore", "diorite_shore", "gravelly_beach", "warm_river",
                    "tropical_beach", "cold_river", "tropical_river", "snowy_diorite_shore"));
        }
        if (mods.isLoaded("expanded_ecosphere")) {
            verifyTerrain(h, "wythers", Set.of("gravelly_river", "black_river", "desert_river", "tropical_forest_river",
                    "gravelly_beach", "desert_beach", "black_beach", "tropical_beach"));
        }
        var water = Reflowing.api().waters(level);
        // The cave mods change the biome layout. Some seed-0 stacks have no channels near spawn.
        int plans = 0;
        record Candidate(BlockPos pos, double score) {}
        var candidates = new ArrayList<Candidate>();
        for (int radius : new int[]{200, 600, 1200}) {
            var plates = water.plates().touchingBox(-radius, -radius, radius, radius);
            if (radius == 200) h.assertTrue(water.plates().ready(plates), "Local stream plans not ready");
            int step = radius == 200 ? 2 : 4;
            for (int x = -radius; x <= radius; x += step) {
                for (int z = -radius; z <= radius; z += step) {
                    for (var plate : plates) {
                        var plan = water.streams().planWithin(plate, x, z);
                        if (plan.none() || !plan.inChannel()) continue;
                        plans++;
                        double score = plan.width() - plan.distance();
                        // The open-water control needs loaded neighbouring blocks too.
                        if ((x & 15) >= 1 && (x & 15) < 14 && (z & 15) >= 1 && (z & 15) < 15) {
                            candidates.add(new Candidate(new BlockPos(x, plan.waterSurfaceY(), z), score));
                        }
                        break;
                    }
                }
            }
            if (!candidates.isEmpty()) break;
        }
        // Plans can cross dry ledges. Locate actual flowing source water before changing any blocks.
        candidates.sort(Comparator.comparingDouble(Candidate::score).reversed());
        BlockPos source = null;
        int checked = 0;
        for (var candidate : candidates) {
            var spot = candidate.pos();
            level.getChunkAt(spot);
            checked++;
            for (int dy = 4; dy >= -5; dy--) {
                var point = spot.above(dy);
                if (!level.getBlockState(point).is(Blocks.WATER)) continue;
                var fluid = level.getFluidState(point);
                if (fluid.isSource() && fluid.getFlow(level, point).horizontalDistanceSqr() > 0.01) {
                    source = point;
                    break;
                }
            }
            if (source != null) break;
        }
        System.out.println("SRFIXES stream samples=" + plans + " checked=" + checked + " source=" + source);
        h.assertTrue(source != null, "No actual moving source at planned channels");
        var state = level.getFluidState(source);
        var original = state.getFlow(level, source);
        for (var p : new BlockPos[]{source.north(),source.south(),source.east(),source.west(),source.below()}) {
            level.setBlockAndUpdate(p, Blocks.STONE.defaultBlockState());
        }
        level.setBlockAndUpdate(source.above(), Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(source, Blocks.WATER.defaultBlockState());
        state = level.getFluidState(source);
        Vec3 before;
        try {
            SrFixes.ENCLOSED.set(false);
            before = state.getFlow(level, source);
        } finally {
            SrFixes.ENCLOSED.set(true);
        }
        var after = state.getFlow(level, source);
        var drop = new ItemEntity(level, source.getX() + .5, source.getY() + .6, source.getZ() + .5,
                new ItemStack(Items.STICK));
        drop.setDeltaMovement(Vec3.ZERO);
        Vec3 start = drop.position();
        for (int i = 0; i < 5; i++) drop.tick();
        double drift = drop.position().subtract(start).horizontalDistance();
        System.out.println("SRFIXES stick drift=" + drift);
        drop.discard();
        level.setBlockAndUpdate(source.east(), Blocks.WATER.defaultBlockState());
        level.setBlockAndUpdate(source.east(2), Blocks.AIR.defaultBlockState());
        var reopened = state.getFlow(level, source);
        System.out.println("SRFIXES flow " + source + " original=" + original + " before=" + before
                + " after=" + after + " reopened=" + reopened);
        h.assertTrue(after.lengthSqr() == 0, "Enclosed water moved");
        h.assertTrue(before.horizontalDistanceSqr() > 0.01, "No current before fix");
        h.assertTrue(reopened.horizontalDistanceSqr() > 0.01, "Flow not restored");
        h.assertTrue(drift < 1.0e-6, "Enclosed item still drifted");
        h.succeed();
    }

    // Check the generated biome palette at the same quart coordinates as the climate sampler.
    private static void verifyRedux(GameTestHelper h) {
        var level = h.getLevel();
        var source = level.getChunkSource();
        var biomes = source.getGenerator().getBiomeSource();
        var sampler = source.randomState().sampler();
        var found = new java.util.HashSet<ResourceLocation>();
        for (int r = 0; r <= 135 && found.size() < 3; r++) {
            for (int x = -r; x <= r; x++) {
                for (int z = -r; z <= r; z++) {
                    if (Math.max(Math.abs(x), Math.abs(z)) != r) continue;
                    var key = biomes.getNoiseBiome(x * 12, 15, z * 12, sampler).unwrapKey().orElseThrow();
                    var id = key.location();
                    if (!id.getNamespace().equals("riverredux") || found.contains(id)) continue;
                    var chunk = level.getChunk(x * 3, z * 3);
                    if (!chunk.getNoiseBiome(x * 12, 15, z * 12).is(key)) continue;
                    int water = 0;
                    for (int dx = 0; dx < 16; dx++) for (int dz = 0; dz < 16; dz++) {
                        for (int y = 58; y <= 66; y++) {
                            if (chunk.getFluidState(x * 48 + dx, y, z * 48 + dz).is(net.minecraft.tags.FluidTags.WATER)) {
                                water++;
                                break;
                            }
                        }
                    }
                    if (water > 0) {
                        System.out.println("SRFIXES generated=" + id + " chunk=" + chunk.getPos() + " wetColumns=" + water);
                        found.add(id);
                    }
                }
            }
        }
        h.assertTrue(found.size() == 3, "Missing River Redux river in generated terrain " + found);
    }

    private static void verifyTerrain(GameTestHelper h, String namespace, Set<String> targets) {
        var level = h.getLevel();
        var source = level.getChunkSource();
        var biomeSource = source.getGenerator().getBiomeSource();
        var sampler = source.randomState().sampler();
        for (int r = 0; r <= 96; r++) {
            for (int i = -r; i <= r; i++) {
                for (int j = -r; j <= r; j++) {
                    if (Math.max(Math.abs(i), Math.abs(j)) != r) continue;
                    var holder = biomeSource.getNoiseBiome(i * 16, 16, j * 16, sampler);
                    var id = holder.unwrapKey().orElseThrow().location();
                    if (!id.getNamespace().equals(namespace) || !targets.contains(id.getPath())) continue;
                    var chunk = level.getChunk(i * 4, j * 4);
                    if (!chunk.getNoiseBiome(i * 16, 16, j * 16).is(holder.unwrapKey().orElseThrow())) continue;
                    System.out.println("SRFIXES biome=" + id + " actual chunk=" + chunk.getPos());
                    return;
                }
            }
        }
        h.fail("No target biome in generated terrain for " + namespace);
    }
}
