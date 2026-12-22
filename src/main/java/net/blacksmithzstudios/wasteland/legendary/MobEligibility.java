package net.blacksmithzstudios.wasteland.legendary;

import net.minecraft.core.registries.BuiltInRegistries;
import net.blacksmithzstudios.wasteland.WastelandConfig;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.neoforged.neoforge.common.Tags;

public final class MobEligibility {

    private MobEligibility() {
    }

    public static boolean isBoss(LivingEntity entity) {
        EntityType<?> type = entity.getType();
        return type == EntityTypes.ENDER_DRAGON
                || type == EntityTypes.WITHER
                || type.builtInRegistryHolder().is(Tags.EntityTypes.BOSSES);
    }

    public static boolean canBeLegendary(LivingEntity entity) {
        if (!WastelandConfig.INCLUDE_BOSSES.get() && isBoss(entity)) {
            return false;
        }

        String id = idOf(entity);
        if (WastelandConfig.MOB_BLACKLIST.get().contains(id)) {
            return false;
        }
        if (WastelandConfig.EXTRA_MOBS.get().contains(id)) {
            return true;
        }
        return entity instanceof Enemy;
    }

    private static String idOf(LivingEntity entity) {
        var key = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        return key != null ? key.toString() : "";
    }
}
