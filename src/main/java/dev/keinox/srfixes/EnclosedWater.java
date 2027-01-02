package dev.keinox.srfixes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;

/** Only inspect loaded chunks. Recheck walls on each query so breaking one restores flow immediately. */
public final class EnclosedWater {
    private static final int MAX_SIDE = 5;
    // Faces of the neighbouring blocks, looking inward towards the water.
    private static final Direction[] FACES = {Direction.EAST, Direction.WEST, Direction.SOUTH, Direction.NORTH};

    private EnclosedWater() {}

    public static Vec3 filter(Level level, BlockPos pos, Vec3 flow) {
        if (flow.y != 0 || flow.horizontalDistanceSqr() == 0) return flow;
        if (!(level.isClientSide() ? SrFixes.enclosedPoolsEnabled() : SrFixes.ENCLOSED.getAsBoolean())) return flow;
        return isEnclosed(level, pos) ? Vec3.ZERO : flow;
    }

    private static boolean solid(BlockState state, Level level, BlockPos pos, Direction face) {
        return state.getFluidState().isEmpty() && state.isFaceSturdy(level, pos, face);
    }

    private static boolean supported(Level level, LevelChunk chunk, BlockPos.MutableBlockPos cursor) {
        cursor.move(Direction.DOWN);
        return solid(chunk.getBlockState(cursor), level, cursor, Direction.UP);
    }

    // At most a 5x5 pool and one ring of neighbours are examined (7x7).
    // Within that window, low three bits of each coordinate uniquely identify a cell.
    private static long cellBit(int x, int z) {
        return 1L << (((z & 7) << 3) | (x & 7));
    }

    // Per-worker scratch contains only coordinates, never levels or chunks.
    private static final class Scratch {
        // Interleaved x/z pairs. All cells in a basin are at the same height.
        final int[] cells = new int[2 * MAX_SIDE * MAX_SIDE];
        final BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        boolean busy;
    }

    private static final ThreadLocal<Scratch> SCRATCH = ThreadLocal.withInitial(Scratch::new);

    private static boolean isEnclosed(Level level, BlockPos pos) {
        int x = pos.getX(), y = pos.getY(), z = pos.getZ();
        int cx = x >> 4, cz = z >> 4;
        var source = level.getChunkSource();
        LevelChunk home = source.getChunkNow(cx, cz);
        if (home == null) return false;
        if (!home.getFluidState(x, y + 1, z).isEmpty() || !home.getFluidState(x, y - 1, z).isEmpty()) return false;
        BlockState center = home.getBlockState(pos);
        if (!center.is(Blocks.WATER) || !center.getFluidState().is(Fluids.WATER)) return false;
        if (MAX_SIDE == 5 && tooWide(home, x, y, z)) return false;
        Scratch scratch = SCRATCH.get();
        // Another mod's block hooks can themselves query flow on this thread.
        if (scratch.busy) scratch = new Scratch();
        scratch.busy = true;
        try {
            return supported(level, home, scratch.cursor.set(x, y, z))
                    && scan(level, home, x, y, z, scratch.cursor, scratch.cells);
        } finally {
            scratch.busy = false;
        }
    }

    // A solid wall must be dry. Six wet blocks through this source rule
    // out an enclosed pool. Probe towards the chunk centre and stay in
    // this loaded chunk, shifting the row inwards near either edge.
    private static boolean tooWide(LevelChunk home, int x, int y, int z) {
        int local = x & 15;
        int dx = local < 8 ? 1 : -1;
        int back = Math.min(2, Math.min(local, 15 - local));
        for (int step = 1; step <= MAX_SIDE - back; step++) {
            if (home.getFluidState(x + dx * step, y, z).isEmpty()) return false;
        }
        for (int step = 1; step <= back; step++) {
            if (home.getFluidState(x - dx * step, y, z).isEmpty()) return false;
        }
        return true;
    }

    private static boolean scan(Level level, LevelChunk home, int x, int y, int z,
                                BlockPos.MutableBlockPos cursor, int[] pending) {
        int cx = x >> 4, cz = z >> 4;
        var source = level.getChunkSource();
        // A 7x7 window crosses at most one chunk boundary on each axis.
        // Keep only call-local references and never request an unloaded chunk.
        LevelChunk acrossX = null, acrossZ = null, diagonal = null;
        pending[0] = x;
        pending[1] = z;
        long seen = cellBit(x, z);
        int size = 2;
        int minX = x, maxX = x, minZ = z, maxZ = z;
        for (int i = 0; i < size; i += 2) {
            int px = pending[i], pz = pending[i + 1];
            for (Direction face : FACES) {
                int nx = px - face.getStepX(), nz = pz - face.getStepZ();
                long bit = cellBit(nx, nz);
                if ((seen & bit) != 0) continue;

                int ncx = nx >> 4, ncz = nz >> 4;
                LevelChunk chunk;
                if (ncx == cx && ncz == cz) {
                    chunk = home;
                } else if (ncz == cz) {
                    if (acrossX == null) acrossX = source.getChunkNow(ncx, ncz);
                    chunk = acrossX;
                } else if (ncx == cx) {
                    if (acrossZ == null) acrossZ = source.getChunkNow(ncx, ncz);
                    chunk = acrossZ;
                } else {
                    if (diagonal == null) diagonal = source.getChunkNow(ncx, ncz);
                    chunk = diagonal;
                }
                if (chunk == null) return false;
                cursor.set(nx, y, nz);
                BlockState state = chunk.getBlockState(cursor);
                if (!state.is(Blocks.WATER)) {
                    // A corner block can seal one face but leave the other side open.
                    if (!solid(state, level, cursor, face)) return false;
                    continue;
                }
                if (!state.getFluidState().is(Fluids.WATER)) return false;
                // A cardinal step can extend at most one bound.
                if (nx < minX) minX = nx;
                else if (nx > maxX) maxX = nx;
                else if (nz < minZ) minZ = nz;
                else if (nz > maxZ) maxZ = nz;
                if (maxX - minX >= MAX_SIDE || maxZ - minZ >= MAX_SIDE) return false;
                if (!supported(level, chunk, cursor) || !chunk.getFluidState(nx, y + 1, nz).isEmpty()) return false;
                seen |= bit;
                pending[size++] = nx;
                pending[size++] = nz;
            }
        }
        return true;
    }
}
