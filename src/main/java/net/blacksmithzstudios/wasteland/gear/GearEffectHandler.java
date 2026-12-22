package net.blacksmithzstudios.wasteland.gear;

import net.blacksmithzstudios.wasteland.WastelandConfig;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.blacksmithzstudios.wasteland.WastelandMod;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Runs the legendary gear effects. Everything is driven off the NBT tag on the stack, so it
 * works the same whether the holder is a legendary mob or the player who looted it from one.
 */
@Mod.EventBusSubscriber(modid = WastelandMod.MOD_ID)
public final class GearEffectHandler {

    /** Worn effects are refreshed on a slow tick; the instances they grant outlast the gap. */
    private static final int WORN_INTERVAL = 20;

    private GearEffectHandler() {
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide() || !WastelandConfig.GEAR_LEGENDS_ENABLED.get()) {
            return;
        }
        LivingEntity victim = event.getEntity();
        float amount = event.getAmount();
        // a shield can still leave a hit of zero here
        if (amount <= 0.0F) {
            return;
        }
        if (event.getSource().getEntity() instanceof LivingEntity attacker) {
            WeaponLegend weapon = GearLegends.weaponOf(attacker.getMainHandItem());
            if (weapon != null) {
                amount = weapon.scaleDamage(victim, amount);
            }
        }
        for (ItemStack piece : victim.getArmorSlots()) {
            ArmorLegend armor = GearLegends.armorOf(piece);
            if (armor != null) {
                amount = armor.scaleDamage(victim, amount);
            }
        }
        event.setAmount(amount);
        applyEffects(victim, event.getSource(), amount);
    }

    private static void applyEffects(LivingEntity victim, DamageSource source, float amount) {
        LivingEntity attacker = source.getEntity() instanceof LivingEntity living ? living : null;
        if (attacker != null) {
            WeaponLegend weapon = GearLegends.weaponOf(attacker.getMainHandItem());
            if (weapon != null) {
                // an explosion setting off another one never ends
                weapon.onHit(attacker, victim, amount, !source.is(DamageTypeTags.IS_EXPLOSION));
            }
        }
        // two thorned wearers would bounce the same hit forever
        if (source.is(DamageTypes.THORNS)) {
            return;
        }
        for (ItemStack piece : victim.getArmorSlots()) {
            ArmorLegend armor = GearLegends.armorOf(piece);
            if (armor != null) {
                armor.onHurt(victim, attacker, amount);
            }
        }
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (!WastelandConfig.GEAR_LEGENDS_ENABLED.get()) {
            return;
        }
        float multiplier = 1.0F;
        for (ItemStack piece : event.getEntity().getArmorSlots()) {
            ArmorLegend armor = GearLegends.armorOf(piece);
            if (armor != null) {
                multiplier = Math.min(multiplier, armor.fallMultiplier());
            }
        }
        if (multiplier < 1.0F) {
            event.setDamageMultiplier(event.getDamageMultiplier() * multiplier);
        }
    }

    @SubscribeEvent
    public static void onTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()
                || entity.tickCount % WORN_INTERVAL != 0
                || !WastelandConfig.GEAR_LEGENDS_ENABLED.get()) {
            return;
        }
        for (ItemStack piece : entity.getArmorSlots()) {
            ArmorLegend armor = GearLegends.armorOf(piece);
            if (armor != null) {
                armor.onWornTick(entity);
            }
        }
    }
}
