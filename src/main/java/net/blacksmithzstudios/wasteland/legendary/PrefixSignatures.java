package net.blacksmithzstudios.wasteland.legendary;

import net.blacksmithzstudios.wasteland.WastelandConfig;
import net.blacksmithzstudios.wasteland.WastelandMod;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = WastelandMod.MOD_ID)
public final class PrefixSignatures {

    private static final int INTERVAL = 12;

    private PrefixSignatures() {
    }

    @SubscribeEvent
    public static void onTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof LivingEntity entity)) {
            return;
        }
        if (!(entity.level() instanceof ServerLevel level) || entity.tickCount % INTERVAL != 0) {
            return;
        }
        if (!WastelandConfig.PREFIX_SIGNATURES.get()) {
            return;
        }

        // cheap filter that avoids creating a data tag on every mob
        if (!entity.hasCustomName()) {
            return;
        }

        double range = WastelandConfig.PARTICLE_RANGE.get();
        if (level.getNearestPlayer(entity, range) == null) {
            return;
        }

        LegendaryPrefix prefix = LegendaryData.prefixOf(entity);
        if (prefix == null) {
            return;
        }

        int count = LegendaryData.hasMutated(entity) && WastelandConfig.MUTATION_PARTICLES.get() ? 4 : 2;
        level.sendParticles(prefix.signature(),
                entity.getX(), entity.getY() + entity.getBbHeight() * 0.6, entity.getZ(),
                count, entity.getBbWidth() * 0.4, entity.getBbHeight() * 0.3, entity.getBbWidth() * 0.4, 0.01);

        if (LegendaryData.hasMutated(entity) && WastelandConfig.MUTATION_PARTICLES.get()) {
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                    entity.getX(), entity.getY() + entity.getBbHeight() * 0.6, entity.getZ(),
                    1, 0.3, 0.3, 0.3, 0.005);
        }
    }

    public static void showLifesteal(LivingEntity attacker) {
        if (!WastelandConfig.PREFIX_SIGNATURES.get() || !(attacker.level() instanceof ServerLevel level)) {
            return;
        }
        level.sendParticles(ParticleTypes.HEART,
                attacker.getX(), attacker.getY() + attacker.getBbHeight(), attacker.getZ(),
                3, 0.3, 0.2, 0.3, 0.02);
    }
}
