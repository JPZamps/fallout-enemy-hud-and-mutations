package net.blacksmithzstudios.wasteland.net;

import net.blacksmithzstudios.wasteland.client.ClientDetection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record DetectionPacket(int state, int closeness) {

    public static void encode(DetectionPacket packet, FriendlyByteBuf buffer) {
        buffer.writeByte(packet.state);
        buffer.writeByte(packet.closeness);
    }

    public static DetectionPacket decode(FriendlyByteBuf buffer) {
        return new DetectionPacket(buffer.readByte(), buffer.readByte());
    }

    public static void handle(DetectionPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientDetection.set(packet.state, packet.closeness)));
        context.get().setPacketHandled(true);
    }
}
