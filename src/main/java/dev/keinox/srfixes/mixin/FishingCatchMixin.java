package dev.keinox.srfixes.mixin;

import dev.keinox.srfixes.FishingCatch;
import dev.keinox.srfixes.SrFixes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(FishingHook.class)
abstract class FishingCatchMixin {
    // NeoForge has already fired ItemFishedEvent and assigned the launch velocity here.
    @ModifyArg(method = "retrieve", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z",
            ordinal = 0), index = 0)
    private Entity srfixes$launchCatch(Entity entity) {
        if (entity instanceof ItemEntity catchItem && SrFixes.fishingEnabled()) {
            FishingCatch.prepareLaunch(catchItem);
        }
        return entity;
    }
}
