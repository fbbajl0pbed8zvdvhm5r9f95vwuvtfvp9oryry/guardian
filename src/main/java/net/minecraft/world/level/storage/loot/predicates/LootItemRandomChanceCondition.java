package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.storage.loot.LootContext;

/**
 * A LootItemCondition that succeeds with a given probability.
 */
public record LootItemRandomChanceCondition(float probability) implements LootItemCondition {
    public static final MapCodec<LootItemRandomChanceCondition> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(Codec.FLOAT.fieldOf("chance").forGetter(LootItemRandomChanceCondition::probability))
            .apply(instance, LootItemRandomChanceCondition::new)
    );

    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.RANDOM_CHANCE;
    }

    public boolean test(LootContext context) {
        return context.getRandom().nextFloat() < this.probability;
    }

    public static LootItemCondition.Builder randomChance(float probability) {
        return () -> new LootItemRandomChanceCondition(probability);
    }
}

