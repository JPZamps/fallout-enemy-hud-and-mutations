package net.blacksmithzstudios.wasteland.client;

import net.blacksmithzstudios.wasteland.WastelandClientConfig;
import net.blacksmithzstudios.wasteland.WastelandMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

// both overlays share one handler because twin nested subscribers once registered the same one twice
@Mod.EventBusSubscriber(modid = WastelandMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class HudOverlays {

    private HudOverlays() {
    }

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("wasteland_target", (gui, graphics, partialTick, width, height) -> {
            if (WastelandClientConfig.HUD_ENABLED.get()) {
                TargetHud.render(graphics, width, partialTick);
            }
        });

        event.registerAboveAll("wasteland_detection", (gui, graphics, partialTick, width, height) -> {
            if (WastelandClientConfig.DETECTION_INDICATOR.get()) {
                DetectionHud.render(graphics, width, height);
            }
        });
    }
}
