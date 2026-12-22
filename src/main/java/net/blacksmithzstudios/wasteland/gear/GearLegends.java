package net.blacksmithzstudios.wasteland.gear;

import net.blacksmithzstudios.wasteland.WastelandNames;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

public final class GearLegends {

    private static final String WEAPON_KEY = "WastelandWeaponLegend";
    private static final String ARMOR_KEY = "WastelandArmorLegend";

    private GearLegends() {
    }

    public static WeaponLegend weaponOf(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null || !tag.contains(WEAPON_KEY) ? null : WeaponLegend.byName(tag.getString(WEAPON_KEY));
    }

    public static ArmorLegend armorOf(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null || !tag.contains(ARMOR_KEY) ? null : ArmorLegend.byName(tag.getString(ARMOR_KEY));
    }

    public static void applyWeapon(ItemStack stack, WeaponLegend legend) {
        stack.getOrCreateTag().putString(WEAPON_KEY, legend.name());
        stack.setHoverName(WastelandNames.modified(legend.displayName(), stack.getItem().getDescription())
                .withStyle(legend.color()));
    }

    public static void applyArmor(ItemStack stack, ArmorLegend legend) {
        stack.getOrCreateTag().putString(ARMOR_KEY, legend.name());
        stack.setHoverName(WastelandNames.modified(legend.displayName(), stack.getItem().getDescription())
                .withStyle(legend.color()));
    }

    public static boolean applyRandom(ItemStack stack, RandomSource random, boolean armor) {
        if (stack.isEmpty()) {
            return false;
        }
        if (armor) {
            applyArmor(stack, ArmorLegend.roll(random));
        } else {
            applyWeapon(stack, WeaponLegend.roll(random));
        }
        return true;
    }
}
