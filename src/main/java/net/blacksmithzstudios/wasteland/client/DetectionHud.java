package net.blacksmithzstudios.wasteland.client;

import net.blacksmithzstudios.wasteland.WastelandClientConfig;
import net.blacksmithzstudios.wasteland.WastelandColors;
import net.blacksmithzstudios.wasteland.WastelandNames;
import net.blacksmithzstudios.wasteland.net.DetectionTracker;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * Fallout's stealth readout: HIDDEN while the area is clear, CAUTION once hostiles are inside
 * the radius, DANGER once one is actually hunting you.
 *
 * The brackets carry the distance the way the original does - wide open when the nearest
 * threat is at the edge of the radius, closing in tight as it approaches. Shown only while
 * crouched, since it is a sneaking tool rather than permanent screen furniture.
 */
public final class DetectionHud {

    private static final int ABOVE_CROSSHAIR = 26;
    private static final int BELOW_CROSSHAIR = 20;
    private static final int BELOW_TARGET = 6;
    // clears the hearts, the armour row, the held item name and the action bar
    private static final int ABOVE_HOTBAR = 80;
    private static final float SCALE = 0.75F;
    private static final int OUTLINE = 0x99000000;

    /** Bracket offset from the label at the two extremes, in scaled pixels. */
    private static final int GAP_FAR = 22;
    private static final int GAP_NEAR = 2;

    private static final int HIDDEN_FALLBACK = 0xFF4CD964;
    private static final int CAUTION_FALLBACK = 0xFFE0B23B;
    private static final int DANGER_FALLBACK = 0xFFF03A2A;

    /** Smooths the bracket travel so it glides instead of stepping twice a second. */
    private static final float EASE_PER_SECOND = 9.75F;
    private static final FrameTimer TIMER = new FrameTimer();
    private static float displayedCloseness;

    private DetectionHud() {
    }

    /** Registered by {@link HudOverlays}. */
    static void render(GuiGraphics graphics, int screenWidth, int screenHeight) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui || minecraft.player.isSpectator()) {
            return;
        }
        if (WastelandClientConfig.DETECTION_ONLY_SNEAKING.get() && !minecraft.player.isCrouching()) {
            return;
        }

        if (ClientDetection.state() == DetectionTracker.UNKNOWN) {
            return;
        }

        MutableComponent label;
        int color;
        switch (ClientDetection.state()) {
            case DetectionTracker.DANGER -> {
                label = WastelandNames.text("detection.danger", "DANGER");
                color = WastelandColors.resolve(WastelandClientConfig.DANGER_COLOR, DANGER_FALLBACK);
            }
            case DetectionTracker.CAUTION -> {
                label = WastelandNames.text("detection.caution", "CAUTION");
                color = WastelandColors.resolve(WastelandClientConfig.CAUTION_COLOR, CAUTION_FALLBACK);
            }
            default -> {
                label = WastelandNames.text("detection.hidden", "HIDDEN");
                color = WastelandColors.resolve(WastelandClientConfig.HIDDEN_COLOR, HIDDEN_FALLBACK);
            }
        }

        float ease = 1.0F - (float) Math.exp(-EASE_PER_SECOND * TIMER.seconds());
        displayedCloseness += (ClientDetection.closeness() - displayedCloseness) * ease;
        int gap = Math.round(GAP_FAR - (GAP_FAR - GAP_NEAR) * displayedCloseness);

        Component text = label.withStyle(ChatFormatting.BOLD);
        Component open = Component.literal("[").withStyle(ChatFormatting.BOLD);
        Component close = Component.literal("]").withStyle(ChatFormatting.BOLD);

        graphics.pose().pushPose();
        graphics.pose().scale(SCALE, SCALE, 1.0F);

        int centreX = Math.round((screenWidth / 2.0F) / SCALE);
        int y = Math.round(top(minecraft, screenHeight) / SCALE);
        int halfLabel = minecraft.font.width(text) / 2;

        draw(graphics, text, centreX - halfLabel, y, color);
        draw(graphics, open, centreX - halfLabel - gap - minecraft.font.width(open), y, color);
        draw(graphics, close, centreX + halfLabel + gap, y, color);

        graphics.pose().popPose();
    }

    private static float top(Minecraft minecraft, int screenHeight) {
        return switch (WastelandClientConfig.DETECTION_POSITION.get()) {
            case ABOVE_CROSSHAIR -> screenHeight / 2.0F - ABOVE_CROSSHAIR;
            case BELOW_CROSSHAIR -> screenHeight / 2.0F + BELOW_CROSSHAIR;
            case TOP_OF_SCREEN -> TargetHud.bottom(minecraft) + BELOW_TARGET;
            case ABOVE_HOTBAR -> screenHeight - ABOVE_HOTBAR;
        };
    }

    /** Draws the glyph with a light black rim on the four cardinal sides. */
    private static void draw(GuiGraphics graphics, Component text, int x, int y, int color) {
        Minecraft minecraft = Minecraft.getInstance();
        graphics.drawString(minecraft.font, text, x - 1, y, OUTLINE, false);
        graphics.drawString(minecraft.font, text, x + 1, y, OUTLINE, false);
        graphics.drawString(minecraft.font, text, x, y - 1, OUTLINE, false);
        graphics.drawString(minecraft.font, text, x, y + 1, OUTLINE, false);
        graphics.drawString(minecraft.font, text, x, y, color, false);
    }
}
