package net.blacksmithzstudios.wasteland.client;

import net.blacksmithzstudios.wasteland.WastelandClientConfig;
import net.blacksmithzstudios.wasteland.WastelandMod;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.gui.overlay.ForgeLayeredDraw;

// both overlays share one handler because twin nested subscribers once registered the same one twice
@Mod.EventBusSubscriber(modid = WastelandMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class HudOverlays {

    private static final ResourceLocation TARGET =
            ResourceLocation.fromNamespaceAndPath(WastelandMod.MOD_ID, "target");
    private static final ResourceLocation DETECTION =
            ResourceLocation.fromNamespaceAndPath(WastelandMod.MOD_ID, "detection");

    private HudOverlays() {
    }

    @SubscribeEvent
    public static void registerOverlays(AddGuiOverlayLayersEvent event) {
        event.getLayeredDraw().addAbove(ForgeLayeredDraw.PRE_SLEEP_STACK, TARGET, ForgeLayeredDraw.CROSSHAIR,
                (GuiGraphics graphics, net.minecraft.client.DeltaTracker delta) -> {
            if (WastelandClientConfig.HUD_ENABLED.get()) {
                TargetHud.render(graphics, graphics.guiWidth(), delta.getGameTimeDeltaPartialTick(false));
            }
        });

        event.getLayeredDraw().addAbove(ForgeLayeredDraw.PRE_SLEEP_STACK, DETECTION, ForgeLayeredDraw.CROSSHAIR,
                (GuiGraphics graphics, net.minecraft.client.DeltaTracker delta) -> {
            if (WastelandClientConfig.DETECTION_INDICATOR.get()) {
                DetectionHud.render(graphics, graphics.guiWidth(), graphics.guiHeight());
            }
        });
    }
}
