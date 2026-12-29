package dev.keinox.srfixes.mixin;

import dev.keinox.srfixes.FoamFilter;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
abstract class FoamMixin {
    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
    private void srfixes$filterFoam(ParticleOptions options, double x, double y, double z,
            double vx, double vy, double vz, CallbackInfoReturnable<Particle> cir) {
        if (FoamFilter.suppress(options)) {
            cir.setReturnValue(null);
        }
    }
}
