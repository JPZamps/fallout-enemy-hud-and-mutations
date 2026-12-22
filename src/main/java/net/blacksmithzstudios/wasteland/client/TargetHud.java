package net.blacksmithzstudios.wasteland.client;

import net.blacksmithzstudios.wasteland.WastelandClientConfig;
import net.blacksmithzstudios.wasteland.WastelandColors;
import net.blacksmithzstudios.wasteland.legendary.MobEligibility;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Locale;

public final class TargetHud {

    private static final int BOSS_BAR_TOP = 5;
    private static final int BOSS_BAR_HEIGHT = 19;

    private static final int BRACKET_ARM = 0;

    private static final int BAR_FILL_FALLBACK = 0xFFF0522A;
    private static final int BAR_LOST_FALLBACK = 0xFF4A1207;
    private static final int NAME_FALLBACK = 0xFFFF3B2A;

    private static final int OUTLINE = 0x99000000;

    private static final float DRAIN_PER_SECOND = 1.2F;
    private static final FrameTimer TIMER = new FrameTimer();

    private static LivingEntity lastTarget;
    private static LivingEntity picked;
    private static int pickedTick = -1;
    private static float displayedFraction;

    private TargetHud() {
    }

    static void reset() {
        lastTarget = null;
        picked = null;
        pickedTick = -1;
    }

    static void render(GuiGraphicsExtractor graphics, int screenWidth, float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.gui.hud.isHidden() || minecraft.player.isSpectator()) {
            return;
        }
        if (minecraft.player.tickCount != pickedTick) {
            pickedTick = minecraft.player.tickCount;
            picked = pickTarget(minecraft, partialTick);
        }
        LivingEntity target = picked;
        if (target == null || !target.isAlive()) {
            lastTarget = null;
            return;
        }
        if (WastelandClientConfig.HUD_SKIP_BOSSES.get() && MobEligibility.isBoss(target)) {
            lastTarget = null;
            return;
        }

        float elapsed = TIMER.seconds();
        float fraction = Math.max(0.0F, Math.min(1.0F, target.getHealth() / target.getMaxHealth()));
        if (target != lastTarget) {
            lastTarget = target;
            displayedFraction = fraction;
        } else if (displayedFraction > fraction) {
            displayedFraction = Math.max(fraction, displayedFraction - DRAIN_PER_SECOND * elapsed);
        } else {
            displayedFraction = fraction;
        }

        int barWidth = WastelandClientConfig.TARGET_BAR_WIDTH.get();
        int barHeight = WastelandClientConfig.TARGET_BAR_HEIGHT.get();
        int topMargin = WastelandClientConfig.TARGET_TOP_MARGIN.get();
        float nameScale = WastelandClientConfig.TARGET_NAME_SCALE.get().floatValue();

        int barFill = WastelandColors.resolve(WastelandClientConfig.TARGET_BAR_COLOR, BAR_FILL_FALLBACK);
        int barLost = WastelandColors.resolve(WastelandClientConfig.TARGET_BAR_LOST_COLOR, BAR_LOST_FALLBACK);
        int nameColor = WastelandColors.resolve(WastelandClientConfig.TARGET_NAME_COLOR, NAME_FALLBACK);

        String name = target.getCustomName() != null
                ? target.getCustomName().getString()
                : target.getType().getDescription().getString();

        int centreX = screenWidth / 2;
        int bossOffset = bossBarOffset(minecraft);
        drawOutlinedName(graphics, minecraft.font, name.toUpperCase(Locale.ROOT),
                centreX, topMargin + bossOffset, nameScale, nameColor);

        int barTop = barTop(minecraft, bossOffset);
        int left = centreX - barWidth / 2;

        drawBracket(graphics, left, barTop, barWidth, barHeight, barFill);

        graphics.fill(left, barTop, left + barWidth, barTop + barHeight, barLost);
        graphics.fill(left, barTop, left + Math.round(barWidth * displayedFraction), barTop + barHeight, barFill);
    }

    private static int barTop(Minecraft minecraft, int bossOffset) {
        float nameScale = WastelandClientConfig.TARGET_NAME_SCALE.get().floatValue();
        return WastelandClientConfig.TARGET_TOP_MARGIN.get() + bossOffset
                + Math.round(minecraft.font.lineHeight * nameScale)
                + WastelandClientConfig.TARGET_NAME_TO_BAR_GAP.get();
    }

    // reserved even with no target so whatever sits below does not jump around
    static int bottom(Minecraft minecraft) {
        int bossOffset = bossBarOffset(minecraft);
        if (!WastelandClientConfig.HUD_ENABLED.get()) {
            return bossOffset;
        }
        return barTop(minecraft, bossOffset) + WastelandClientConfig.TARGET_BAR_HEIGHT.get();
    }

    private static int bossBarOffset(Minecraft minecraft) {
        int bars = minecraft.gui.hud.getBossOverlay().events.size();
        return bars == 0 ? 0 : BOSS_BAR_TOP + bars * BOSS_BAR_HEIGHT;
    }

    // the vanilla crosshair pick stops at melee reach
    private static LivingEntity pickTarget(Minecraft minecraft, float partialTick) {
        Entity camera = minecraft.getCameraEntity();
        if (camera == null) {
            return null;
        }

        double range = WastelandClientConfig.TARGET_RANGE.get();
        Vec3 eye = camera.getEyePosition(partialTick);
        Vec3 look = camera.getViewVector(partialTick);
        Vec3 end = eye.add(look.scale(range));

        BlockHitResult blocked = camera.level().clip(new ClipContext(
                eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, camera));
        double limit = blocked.getType() == HitResult.Type.MISS
                ? range
                : blocked.getLocation().distanceTo(eye);

        AABB search = camera.getBoundingBox().expandTowards(look.scale(limit)).inflate(1.0);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(camera, eye, eye.add(look.scale(limit)),
                search, candidate -> !candidate.isSpectator() && candidate.isPickable(), limit * limit);

        return hit != null && hit.getEntity() instanceof LivingEntity living ? living : null;
    }

    private static void drawBracket(GuiGraphicsExtractor graphics, int left, int barTop,
                                    int barWidth, int barHeight, int color) {
        int outerLeft = left - 1;
        int outerRight = left + barWidth + 1;
        int floor = barTop + barHeight;
        int armTop = barTop - BRACKET_ARM;

        graphics.fill(outerLeft, floor, outerRight, floor + 1, color);
        graphics.fill(outerLeft, armTop, left, floor, color);
        graphics.fill(left + barWidth, armTop, outerRight, floor, color);
    }

    private static void drawOutlinedName(GuiGraphicsExtractor graphics, Font font, String name,
                                         int centreX, int top, float scale, int color) {
        Component label = Component.literal(name).withStyle(ChatFormatting.BOLD);

        graphics.pose().pushMatrix();
        graphics.pose().scale(scale, scale);

        int x = Math.round(centreX / scale) - font.width(label) / 2;
        int y = Math.round(top / scale);

        graphics.text(font, label, x - 1, y, OUTLINE, false);
        graphics.text(font, label, x + 1, y, OUTLINE, false);
        graphics.text(font, label, x, y - 1, OUTLINE, false);
        graphics.text(font, label, x, y + 1, OUTLINE, false);
        graphics.text(font, label, x, y, color, false);

        graphics.pose().popMatrix();
    }
}
