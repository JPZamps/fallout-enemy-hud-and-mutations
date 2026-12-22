package net.blacksmithzstudios.wasteland.client;

import net.blacksmithzstudios.wasteland.WastelandMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;

@Mod.EventBusSubscriber(modid = WastelandMod.MOD_ID, value = Dist.CLIENT)
public final class ClientSession {

    private ClientSession() {
    }

    @SubscribeEvent
    public static void onLeave(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientDetection.reset();
        TargetHud.reset();
    }
}
