package dev.keinox.srfixes;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;

public final class FishingCatch {
    private FishingCatch() {}

    /** Keep the current from taking over the first tick of a newly reeled-in catch. */
    public static void prepareLaunch(ItemEntity item) {
        if (item.getDeltaMovement().y <= 0.0 || item.touchingUnloadedChunk()) {
            return;
        }
        Level level = item.level();
        BlockPos pos = item.blockPosition();
        FluidState water = level.getFluidState(pos);
        if (!water.isSource() || !water.is(FluidTags.WATER)
                || !level.getFluidState(pos.above()).isEmpty()
                || item.getY() > pos.getY() + water.getHeight(level, pos)
                || water.getFlow(level, pos).horizontalDistanceSqr() < 1.0e-8) {
            return;
        }

        // Clear the surface block itself. Check the full swept volume so a lily pad,
        // waterlogged block or low ceiling cannot be skipped by the lift.
        double y = pos.getY() + 1.0;
        if (level.noCollision(item, item.getBoundingBox().expandTowards(0, y - item.getY(), 0))) {
            item.setPos(item.getX(), y, item.getZ());
        }
    }
}
