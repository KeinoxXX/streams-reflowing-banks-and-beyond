package dev.keinox.srfixes;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** The complete wire format. Never include local graphics, file names or arbitrary config keys. */
record ServerRules(boolean fishing, boolean enclosedPools, boolean airships) implements CustomPacketPayload {
    static final Type<ServerRules> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SrFixes.ID, "rules"));
    static final StreamCodec<ByteBuf, ServerRules> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, ServerRules::fishing,
            ByteBufCodecs.BOOL, ServerRules::enclosedPools,
            ByteBufCodecs.BOOL, ServerRules::airships,
            ServerRules::new);

    static ServerRules local() {
        return new ServerRules(SrFixes.FISHING.getAsBoolean(), SrFixes.ENCLOSED.getAsBoolean(),
                SrFixes.AIRSHIPS.getAsBoolean());
    }

    @Override
    public Type<ServerRules> type() {
        return TYPE;
    }
}
