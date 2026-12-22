package net.blacksmithzstudios.wasteland.legendary;

import net.blacksmithzstudios.wasteland.WastelandConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.gamerules.GameRules;

import java.util.ArrayList;
import java.util.List;

// spawned directly because the ender dragon rolls no loot table
public final class BossSpoils {

    private BossSpoils() {
    }

    public static void dropFor(LivingEntity entity) {
        if (!WastelandConfig.BOSS_SPOILS_ENABLED.get() || !MobEligibility.isBoss(entity)) {
            return;
        }

        if (!(entity.level() instanceof ServerLevel level) || !level.getGameRules().get(GameRules.MOB_DROPS)) {
            return;
        }

        RandomSource random = entity.getRandom();
        List<ItemStack> drops = new ArrayList<>();

        if (entity.getType() == EntityTypes.WITHER) {
            drops.add(stack(Items.NETHER_STAR, 1, 2, random));
            drops.add(stack(Items.DIAMOND, 4, 8, random));
            drops.add(stack(Items.NETHERITE_SCRAP, 2, 5, random));
        } else if (entity.getType() == EntityTypes.ENDER_DRAGON) {
            drops.add(stack(Items.NETHERITE_INGOT, 1, 3, random));
            List<Item> pool = DimensionSpoils.endPool();
            int rolls = 3 + random.nextInt(4);
            for (int i = 0; i < rolls; i++) {
                drops.add(new ItemStack(pool.get(random.nextInt(pool.size())), 1 + random.nextInt(2)));
            }
        } else {
            return;
        }

        int multiplier = 1;
        if (LegendaryData.prefixOf(entity) != null) {
            multiplier = LegendaryData.hasMutated(entity) ? 3 : 2;
        }

        for (ItemStack stack : drops) {
            for (int i = 0; i < multiplier; i++) {
                level.addFreshEntity(new ItemEntity(level,
                        entity.getX(), entity.getY() + 0.5, entity.getZ(), stack.copy()));
            }
        }
    }

    private static ItemStack stack(Item item, int min, int max, RandomSource random) {
        return new ItemStack(item, min + random.nextInt(max - min + 1));
    }
}
