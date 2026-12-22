package net.blacksmithzstudios.wasteland.net;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record DetectionPayload(int state, int closeness) {

    public static final StreamCodec<RegistryFriendlyByteBuf, DetectionPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, DetectionPayload::state,
            ByteBufCodecs.VAR_INT, DetectionPayload::closeness,
            DetectionPayload::new);
}
