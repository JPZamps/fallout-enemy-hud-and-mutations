package net.blacksmithzstudios.wasteland.net;

import net.blacksmithzstudios.wasteland.WastelandMod;
import net.blacksmithzstudios.wasteland.client.ClientDetection;
import net.minecraft.resources.Identifier;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.SimpleChannel;

public final class WastelandNetwork {

    public static final SimpleChannel CHANNEL = ChannelBuilder
            .named(Identifier.fromNamespaceAndPath(WastelandMod.MOD_ID, "main"))
            .networkProtocolVersion(1)
            .simpleChannel();

    private WastelandNetwork() {
    }

    public static void register() {
        CHANNEL.messageBuilder(DetectionPayload.class, NetworkDirection.PLAY_TO_CLIENT)
                .codec(DetectionPayload.STREAM_CODEC)
                .consumerMainThread((payload, context) ->
                        ClientDetection.set(payload.state(), payload.closeness()))
                .add();
        CHANNEL.build();
    }
}
