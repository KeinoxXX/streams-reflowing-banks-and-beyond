package dev.keinox.srfixes.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.keinox.srfixes.SrFixes;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Structure.class)
abstract class AirshipMixin {
    @Unique
    private static final TagKey<Structure> srfixes$airships = TagKey.create(
            Registries.STRUCTURE, ResourceLocation.fromNamespaceAndPath(SrFixes.ID, "airships"));

    // Vanilla already selected the position, checked the biome and built the pieces.
    // Keep the complete start for explicitly tagged airships before 2D return filters.
    @Inject(method = "generate", cancellable = true, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/structure/StructureStart;isValid()Z"))
    private void srfixes$keepAirship(CallbackInfoReturnable<StructureStart> result,
            @Local(argsOnly = true) RegistryAccess registries, @Local(argsOnly = true) ChunkGenerator generator,
            @Local StructureStart start) {
        if (!start.isValid()) return;
        // Most worlds have no airships. Check the live tag so a data pack can
        // still opt in after a reload, even without When Dungeons Arise installed.
        var structures = registries.registryOrThrow(Registries.STRUCTURE);
        var ships = structures.getTag(srfixes$airships).orElse(null);
        if (ships == null || ships.size() == 0) return;
        if (SrFixes.airshipsEnabled() && ships.contains(structures.wrapAsHolder(start.getStructure()))
                && start.getBoundingBox().minY() >= generator.getSeaLevel() + 96) {
            result.setReturnValue(start);
        }
    }
}
