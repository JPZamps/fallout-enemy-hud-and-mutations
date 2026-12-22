package net.blacksmithzstudios.wasteland.client;

import net.blacksmithzstudios.wasteland.WastelandMod;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

@EventBusSubscriber(modid = WastelandMod.MOD_ID, value = Dist.CLIENT)
public final class ClientSession {

    private ClientSession() {
    }

    @SubscribeEvent
    public static void onLeave(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientDetection.reset();
        TargetHud.reset();
    }
}
