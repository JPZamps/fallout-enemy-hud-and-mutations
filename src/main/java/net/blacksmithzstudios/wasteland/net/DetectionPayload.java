package net.blacksmithzstudios.wasteland.net;

import io.netty.buffer.ByteBuf;
import net.blacksmithzstudios.wasteland.WastelandMod;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record DetectionPayload(int state, int closeness) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<DetectionPayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(WastelandMod.MOD_ID, "detection"));

    public static final StreamCodec<ByteBuf, DetectionPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, DetectionPayload::state,
            ByteBufCodecs.VAR_INT, DetectionPayload::closeness,
            DetectionPayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
