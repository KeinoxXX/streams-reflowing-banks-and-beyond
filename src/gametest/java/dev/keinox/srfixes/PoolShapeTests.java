package dev.keinox.srfixes;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(SrFixes.ID)
@PrefixGameTestTemplate(false)
public final class PoolShapeTests {
    private static final Vec3 CURRENT = new Vec3(-.6, 0, .8);

    @GameTest(template = "test_empty")
    public static void rectangles(GameTestHelper h) {
        var level = h.getLevel();
        var start = h.absolutePos(new BlockPos(2, 2, 2));
        int checked = 0;
        for (int width = 1; width <= 6; width++) {
            for (int length = 1; length <= 6; length++) {
                for (int x = -1; x <= width; x++) {
                    for (int z = -1; z <= length; z++) {
                        var cell = start.offset(x, 0, z);
                        boolean wall = x == -1 || x == width || z == -1 || z == length;
                        level.setBlock(cell.below(), Blocks.STONE.defaultBlockState(), 2);
                        level.setBlock(cell, (wall ? Blocks.STONE : Blocks.WATER).defaultBlockState(), 2);
                    }
                }
                Vec3 expected = width <= 5 && length <= 5 ? Vec3.ZERO : CURRENT;
                for (int x = 0; x < width; x++) {
                    for (int z = 0; z < length; z++) {
                        var pos = start.offset(x, 0, z);
                        h.assertTrue(EnclosedWater.filter(level, pos, CURRENT) == expected,
                                "Wrong result for " + width + "x" + length + " at " + pos);
                        checked++;
                    }
                }
            }
        }
        wetRow(h);
        System.out.println("SRFIXES pool rectangles=36 source positions=" + checked);
        h.succeed();
    }

    // Slide a narrow pool through every local x coordinate. Water on the
    // far side of the walls must never count towards the width.
    private static void wetRow(GameTestHelper h) {
        var level = h.getLevel();
        var row = h.absolutePos(BlockPos.ZERO).atY(280);
        for (int x = -6; x <= 26; x++) {
            var p = row.east(x);
            level.setBlock(p.below(), Blocks.STONE.defaultBlockState(), 2);
            level.setBlock(p.north(), Blocks.STONE.defaultBlockState(), 2);
            level.setBlock(p.south(), Blocks.STONE.defaultBlockState(), 2);
            level.setBlock(p, Blocks.WATER.defaultBlockState(), 2);
        }
        for (int start = 0; start < 16; start++) {
            var first = row.east(start);
            level.setBlock(first.west(), Blocks.STONE.defaultBlockState(), 2);
            level.setBlock(first.east(5), Blocks.STONE.defaultBlockState(), 2);
            for (int i = 0; i < 5; i++) {
                h.assertTrue(EnclosedWater.filter(level, first.east(i), CURRENT) == Vec3.ZERO,
                        "Looked past a wall at offset " + start + ", source " + i);
            }
            level.setBlock(first.east(5), Blocks.WATER.defaultBlockState(), 2);
            h.assertTrue(EnclosedWater.filter(level, first, CURRENT) == CURRENT, "Missed open row at " + start);
            level.setBlock(first.west(), Blocks.WATER.defaultBlockState(), 2);
        }
    }

    @GameTest(template = "test_empty")
    public static void gapsAndCorners(GameTestHelper h) {
        var level = h.getLevel();
        var center = h.absolutePos(new BlockPos(5, 2, 5));
        // A cross touches both limits. Water just beyond the walls is disconnected.
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                var pos = center.offset(x, 0, z);
                boolean arm = (x == 0 || z == 0) && Math.max(Math.abs(x), Math.abs(z)) <= 2;
                boolean outside = Math.abs(x) == 4 || Math.abs(z) == 4;
                level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), 2);
                level.setBlock(pos, (arm || outside ? Blocks.WATER : Blocks.STONE).defaultBlockState(), 2);
            }
        }
        var wall = center.east(3);
        h.assertTrue(EnclosedWater.filter(level, center, CURRENT) == Vec3.ZERO, "Looked through a dry wall");
        var wetWall = Blocks.STONE_SLAB.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true);
        level.setBlock(wall, wetWall, 2);
        h.assertTrue(EnclosedWater.filter(level, center, CURRENT) == CURRENT, "Accepted a waterlogged wall");
        level.setBlock(wall, Blocks.WATER.defaultBlockState(), 2);
        h.assertTrue(EnclosedWater.filter(level, center, CURRENT) == CURRENT, "Accepted a wide branch");
        level.setBlock(wall, Blocks.STONE.defaultBlockState(), 2);
        h.assertTrue(EnclosedWater.filter(level, center, CURRENT) == Vec3.ZERO, "Repair was not immediate");
        level.setBlock(center.below(), Blocks.WATER.defaultBlockState(), 2);
        h.assertTrue(EnclosedWater.filter(level, center, CURRENT) == CURRENT, "Changed deep water");
        level.setBlock(center.below(), Blocks.STONE.defaultBlockState(), 2);
        h.assertTrue(EnclosedWater.filter(level, center, Vec3.ZERO) == Vec3.ZERO, "Modified zero vector");
        h.succeed();
    }

    @GameTest(template = "test_empty")
    public static void unloadedChunk(GameTestHelper h) {
        var level = h.getLevel();
        var far = h.absolutePos(BlockPos.ZERO).offset(16384, 0, -16384);
        var chunks = level.getChunkSource();
        int cx = far.getX() >> 4, cz = far.getZ() >> 4;
        h.assertTrue(chunks.getChunkNow(cx, cz) == null, "Control chunk already loaded");
        h.assertTrue(EnclosedWater.filter(level, far, CURRENT) == CURRENT, "Unloaded water changed");
        h.assertTrue(chunks.getChunkNow(cx, cz) == null, "A flow query loaded a remote chunk");
        h.succeed();
    }
}
