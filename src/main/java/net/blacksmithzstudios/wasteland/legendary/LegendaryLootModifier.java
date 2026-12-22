package net.blacksmithzstudios.wasteland.legendary;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.blacksmithzstudios.wasteland.WastelandConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class LegendaryLootModifier extends LootModifier {

    public static final MapCodec<LegendaryLootModifier> CODEC = RecordCodecBuilder.mapCodec(
            instance -> LootModifier.codecStart(instance).apply(instance, LegendaryLootModifier::new));

    public LegendaryLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(LootTable table, ObjectArrayList<ItemStack> loot,
                                                           LootContext context) {
        if (!WastelandConfig.LOOT_ENABLED.get()) {
            return loot;
        }

        Entity killed = context.getOptionalParameter(LootContextParams.THIS_ENTITY);
        if (!(killed instanceof LivingEntity entity)) {
            return loot;
        }

        // blocks broken by a wither also roll with the wither as the entity but only deaths have a source
        if (context.getOptionalParameter(LootContextParams.DAMAGE_SOURCE) == null) {
            return loot;
        }

        List<ItemStack> spoils = DimensionSpoils.roll(entity, context.getRandom());

        LegendaryPrefix prefix = LegendaryData.prefixOf(entity);
        EliteRank elite = LegendaryData.eliteOf(entity);
        if (prefix == null && elite == null) {
            loot.addAll(spoils);
            return loot;
        }

        boolean mutated = prefix != null && LegendaryData.hasMutated(entity);

        int copies = 1;
        if (elite != null && WastelandConfig.ELITE_LOOT.get()) {
            copies = elite.lootCopies();
        }
        if (mutated && WastelandConfig.DOUBLE_VANILLA_LOOT.get()) {
            copies *= 2;
        }
        if (copies > 1) {
            ObjectArrayList<ItemStack> original = new ObjectArrayList<>(loot);
            for (int i = 1; i < copies; i++) {
                for (ItemStack stack : original) {
                    loot.add(stack.copy());
                }
            }
        }
        // added after the copies so a high rank does not multiply netherite
        loot.addAll(spoils);

        var registries = context.getLevel().registryAccess();
        var random = context.getRandom();

        if (prefix != null) {
            loot.addAll(LegendaryLoot.buildDrops(registries, random, prefix,
                    WastelandConfig.BONUS_LOOT_ROLLS.get(), mutated));
        }

        if (elite != null && WastelandConfig.ELITE_LOOT.get()) {
            loot.addAll(LegendaryLoot.buildEliteDrops(registries, random, elite,
                    prefix == null && elite.dropsSignatureGear()));
        }

        loot.addAll(MobLootRules.rollFor(entity, random, mutated));
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
