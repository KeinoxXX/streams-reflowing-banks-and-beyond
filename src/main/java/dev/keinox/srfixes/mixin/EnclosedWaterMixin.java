package dev.keinox.srfixes.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.keinox.srfixes.EnclosedWater;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FluidState.class)
abstract class EnclosedWaterMixin {
    @ModifyReturnValue(method = "getFlow", at = @At("RETURN"))
    private Vec3 srfixes$stillBasin(Vec3 velocity, BlockGetter world, BlockPos pos) {
        if (velocity != Vec3.ZERO && world instanceof Level level && ((FluidState) (Object) this).is(Fluids.WATER)) {
            return EnclosedWater.filter(level, pos, velocity);
        }
        return velocity;
    }
}
