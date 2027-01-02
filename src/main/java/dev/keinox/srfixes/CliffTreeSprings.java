package dev.keinox.srfixes;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

/** Loaded by the conditional modifier only for CliffTree with VanillaBackport. */
enum CliffTreeSprings implements BiomeModifier {
    INSTANCE;

    static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(SrFixes.ID, "clifftree_springs");
    private static final ResourceLocation CAVES = ResourceLocation.withDefaultNamespace("sulfur_caves");
    private static final ResourceLocation SPRING = ResourceLocation.withDefaultNamespace("rooted_sulfur_spring");
    private static final MapCodec<CliffTreeSprings> CODEC = MapCodec.unit(INSTANCE);

    static void register(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, ID, () -> CODEC);
    }

    @Override
    public MapCodec<CliffTreeSprings> codec() {
        return CODEC;
    }

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase != Phase.AFTER_EVERYTHING || !biome.is(CAVES)) return;

        // CliffTree orders this spring before its sulfur deposits. VanillaBackport
        // can append it again after them, forming a cycle in Minecraft's feature sort.
        var lakes = builder.getGenerationSettings().getFeatures(GenerationStep.Decoration.LAKES);
        boolean found = false;
        for (var it = lakes.iterator(); it.hasNext();) {
            if (!it.next().is(SPRING)) continue;
            if (found) it.remove();
            found = true;
        }
    }
}
