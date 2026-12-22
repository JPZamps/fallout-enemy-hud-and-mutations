package net.blacksmithzstudios.wasteland;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import net.blacksmithzstudios.wasteland.gear.GearLegends;
import net.blacksmithzstudios.wasteland.legendary.LegendaryLootModifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.slf4j.Logger;

@Mod(WastelandMod.MOD_ID)
public class WastelandMod {

    public static final String MOD_ID = "wasteland";
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, MOD_ID);

    static {
        LOOT_MODIFIERS.register("legendary_bonus", () -> LegendaryLootModifier.CODEC);
    }

    public WastelandMod(IEventBus modBus, ModContainer container) {
        LOOT_MODIFIERS.register(modBus);
        GearLegends.COMPONENTS.register(modBus);

        container.registerConfig(ModConfig.Type.COMMON, WastelandConfig.SPEC,
                "falloutenemyhud-common.toml");
        container.registerConfig(ModConfig.Type.CLIENT, WastelandClientConfig.SPEC,
                "falloutenemyhud-client.toml");

        LOGGER.info("Fallout Enemy HUD and Mutations loaded");
    }
}
