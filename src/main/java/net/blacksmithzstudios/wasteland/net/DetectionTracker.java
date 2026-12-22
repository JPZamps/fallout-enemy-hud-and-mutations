package net.blacksmithzstudios.wasteland.net;

import net.blacksmithzstudios.wasteland.WastelandConfig;
import net.blacksmithzstudios.wasteland.WastelandMod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = WastelandMod.MOD_ID)
public final class DetectionTracker {

    public static final int HIDDEN = 0;
    public static final int CAUTION = 1;
    public static final int DANGER = 2;
    public static final int UNKNOWN = 3;

    private static final int INTERVAL = 10;
    private static final int STANDING_INTERVAL = 20;

    private static final Map<UUID, Integer> lastSent = new HashMap<>();

    private DetectionTracker() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        int interval = player.isCrouching() ? INTERVAL : STANDING_INTERVAL;
        if (player.tickCount % interval != 0) {
            return;
        }

        int packed = WastelandConfig.DETECTION_ENABLED.get() ? compute(player) : UNKNOWN * 1000;
        Integer previous = lastSent.get(player.getUUID());
        if (previous != null && previous == packed) {
            return;
        }
        lastSent.put(player.getUUID(), packed);
        WastelandNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new DetectionPacket(packed / 1000, packed % 1000));
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        lastSent.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        lastSent.remove(event.getEntity().getUUID());
    }

    private static int compute(ServerPlayer player) {
        double cautionRange = WastelandConfig.DETECTION_RANGE.get();
        double dangerRange = Math.max(cautionRange, WastelandConfig.DANGER_RANGE.get());

        AABB box = player.getBoundingBox().inflate(dangerRange);

        int state = HIDDEN;
        double nearestHunterSqr = Double.MAX_VALUE;
        double nearestNearbySqr = Double.MAX_VALUE;

        for (Mob mob : player.level().getEntitiesOfClass(Mob.class, box,
                candidate -> candidate.isAlive() && candidate instanceof Enemy)) {
            double distanceSqr = mob.distanceToSqr(player);

            if (mob.getTarget() == player && distanceSqr <= dangerRange * dangerRange) {
                state = DANGER;
                nearestHunterSqr = Math.min(nearestHunterSqr, distanceSqr);
                continue;
            }

            if (distanceSqr <= cautionRange * cautionRange) {
                state = Math.max(state, CAUTION);
                nearestNearbySqr = Math.min(nearestNearbySqr, distanceSqr);
            }
        }

        double nearestSqr = state == DANGER ? nearestHunterSqr : nearestNearbySqr;
        double against = state == DANGER ? dangerRange : cautionRange;

        int closeness = 0;
        if (nearestSqr < Double.MAX_VALUE) {
            double nearest = Math.sqrt(nearestSqr);
            closeness = (int) Math.round(Math.max(0.0, Math.min(1.0, 1.0 - nearest / against)) * 100);
        }
        return state * 1000 + closeness;
    }
}
