package net.blacksmithzstudios.wasteland.gear;

import net.blacksmithzstudios.wasteland.WastelandConfig;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.blacksmithzstudios.wasteland.WastelandMod;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = WastelandMod.MOD_ID)
public final class GearEffectHandler {

    private static final int WORN_INTERVAL = 20;

    private GearEffectHandler() {
    }

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Pre event) {
        if (event.getEntity().level().isClientSide() || !WastelandConfig.GEAR_LEGENDS_ENABLED.get()) {
            return;
        }
        LivingEntity victim = event.getEntity();
        float amount = event.getNewDamage();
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
        event.setNewDamage(amount);
    }

    // side effects wait for post because neoforge throws if the victim dies during pre
    @SubscribeEvent
    public static void afterDamage(LivingDamageEvent.Post event) {
        if (event.getEntity().level().isClientSide() || !WastelandConfig.GEAR_LEGENDS_ENABLED.get()) {
            return;
        }
        float dealt = event.getNewDamage()
                + event.getReduction(DamageContainer.Reduction.ABSORPTION);
        if (dealt > 0.0F) {
            applyEffects(event.getEntity(), event.getSource(), dealt);
        }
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
    public static void onTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity entity)) {
            return;
        }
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
