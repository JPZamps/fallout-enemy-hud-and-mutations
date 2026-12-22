package net.blacksmithzstudios.wasteland;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.Locale;

public final class WastelandNames {

    private WastelandNames() {
    }

    // the fallback keeps names readable on items left behind after the mod is removed
    public static MutableComponent of(String group, Enum<?> value, String english) {
        return text(group + "." + value.name().toLowerCase(Locale.ROOT), english);
    }

    public static MutableComponent text(String key, String english) {
        return Component.translatableWithFallback(WastelandMod.MOD_ID + "." + key, english);
    }

    // word order belongs to the language file
    public static MutableComponent modified(Component modifier, Component base) {
        return Component.translatableWithFallback(WastelandMod.MOD_ID + ".name.modified", "%1$s %2$s", modifier, base);
    }

    public static MutableComponent legendary(Component base) {
        return modified(text("name.legendary", "Legendary"), base);
    }

    public static MutableComponent marked(String symbol, Component base) {
        return Component.literal(symbol + " ").append(base);
    }
}
