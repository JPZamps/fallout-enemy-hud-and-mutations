package net.blacksmithzstudios.wasteland.net;

import net.blacksmithzstudios.wasteland.WastelandMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class WastelandNetwork {

    private static final String VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(WastelandMod.MOD_ID, "main"),
            () -> VERSION,
            VERSION::equals,
            VERSION::equals);

    private static int nextId = 0;

    private WastelandNetwork() {
    }

    public static void register() {
        CHANNEL.registerMessage(nextId++, DetectionPacket.class,
                DetectionPacket::encode, DetectionPacket::decode, DetectionPacket::handle);
    }
}
