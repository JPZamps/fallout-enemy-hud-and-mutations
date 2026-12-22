package net.blacksmithzstudios.wasteland.legendary;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.blacksmithzstudios.wasteland.WastelandConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Adds legendary and elite rewards through the loot table rather than by spawning items on
 * death.
 *
 * Going through the table is what makes the mod cooperate with everything else installed:
 * Looting, other mods' loot modifiers and datapack overrides all see these drops, and the
 * multipliers below apply to whatever a modded mob normally drops, not just to our own items.
 */
public class LegendaryLootModifier extends LootModifier {

    public static final MapCodec<LegendaryLootModifier> CODEC = RecordCodecBuilder.mapCodec(
            instance -> LootModifier.codecStart(instance).apply(instance, LegendaryLootModifier::new));

    /** 26.2 gives every loot modifier an explicit priority alongside its conditions. */
    public LegendaryLootModifier(LootItemCondition[] conditions, int priority) {
        super(conditions, priority);
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (!WastelandConfig.LOOT_ENABLED.get()) {
            return loot;
        }

        Entity killed = context.getOptionalParameter(LootContextParams.THIS_ENTITY);
        if (!(killed instanceof LivingEntity entity)) {
            return loot;
        }

        // Every loot table runs through here, not just the ones rolled on death. A block
        // destroyed by the Wither rolls its own table with THIS_ENTITY set to the Wither,
        // which made a legendary Wither rain legendary loot with every block it broke.
        // Only a death has a damage source.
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

        // How many times the mob's own table is repeated. An elite that took five times as
        // long to kill should not pay out like an ordinary mob, and a mutation doubles again.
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

        // An elite that is not also legendary still deserves supplies, and the upper ranks
        // deserve a signature piece of their own.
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
