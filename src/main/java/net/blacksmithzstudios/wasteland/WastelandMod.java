package net.blacksmithzstudios.wasteland;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import net.blacksmithzstudios.wasteland.gear.GearLegends;
import net.blacksmithzstudios.wasteland.legendary.LegendaryLootModifier;
import net.blacksmithzstudios.wasteland.net.WastelandNetwork;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

@Mod(WastelandMod.MOD_ID)
public class WastelandMod {

    public static final String MOD_ID = "wasteland";
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, MOD_ID);

    static {
        LOOT_MODIFIERS.register("legendary_bonus", () -> LegendaryLootModifier.CODEC);
    }

    public WastelandMod(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();
        LOOT_MODIFIERS.register(modBus);
        GearLegends.COMPONENTS.register(modBus);
        WastelandNetwork.register();

        context.registerConfig(ModConfig.Type.COMMON, WastelandConfig.SPEC,
                "falloutenemyhud-common.toml");
        context.registerConfig(ModConfig.Type.CLIENT, WastelandClientConfig.SPEC,
                "falloutenemyhud-client.toml");

        LOGGER.info("Fallout Enemy HUD and Mutations loaded");
    }
}
