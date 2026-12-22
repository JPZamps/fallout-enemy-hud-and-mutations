package net.blacksmithzstudios.wasteland.gear;

import com.mojang.serialization.Codec;
import net.blacksmithzstudios.wasteland.WastelandMod;
import net.blacksmithzstudios.wasteland.WastelandNames;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.component.DataComponents;

import java.util.function.Supplier;

public final class GearLegends {

    public static final DeferredRegister<DataComponentType<?>> COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, WastelandMod.MOD_ID);

    public static final Supplier<DataComponentType<String>> WEAPON_LEGEND =
            COMPONENTS.register("weapon_legend", () -> DataComponentType.<String>builder()
                    .persistent(Codec.STRING)
                    .networkSynchronized(ByteBufCodecs.STRING_UTF8)
                    .build());

    public static final Supplier<DataComponentType<String>> ARMOR_LEGEND =
            COMPONENTS.register("armor_legend", () -> DataComponentType.<String>builder()
                    .persistent(Codec.STRING)
                    .networkSynchronized(ByteBufCodecs.STRING_UTF8)
                    .build());

    private GearLegends() {
    }

    public static WeaponLegend weaponOf(ItemStack stack) {
        String name = stack.get(WEAPON_LEGEND.get());
        return name == null ? null : WeaponLegend.byName(name);
    }

    public static ArmorLegend armorOf(ItemStack stack) {
        String name = stack.get(ARMOR_LEGEND.get());
        return name == null ? null : ArmorLegend.byName(name);
    }

    public static void applyWeapon(ItemStack stack, WeaponLegend legend) {
        stack.set(WEAPON_LEGEND.get(), legend.name());
        rename(stack, legend.displayName(), legend.color());
    }

    public static void applyArmor(ItemStack stack, ArmorLegend legend) {
        stack.set(ARMOR_LEGEND.get(), legend.name());
        rename(stack, legend.displayName(), legend.color());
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

    private static void rename(ItemStack stack, Component prefix, net.minecraft.ChatFormatting color) {
        stack.set(DataComponents.CUSTOM_NAME, WastelandNames.modified(prefix, stack.getItem().getName(stack))
                .withStyle(color));
    }
}
