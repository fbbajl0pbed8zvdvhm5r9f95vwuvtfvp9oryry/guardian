package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import net.minecraft.world.level.storage.loot.LootContext;

public record LootItemRandomChanceCondition(float probability) implements LootItemCondition {
    public static final Codec<LootItemRandomChanceCondition> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.FLOAT.fieldOf("chance").forGetter(LootItemRandomChanceCondition::probability)).apply(instance, (Function)(LootItemRandomChanceCondition::new));
    });

    public LootItemRandomChanceCondition(float f) {
        this.probability = f;
    }

    public LootItemConditionType getType() {
        return LootItemConditions.RANDOM_CHANCE;
    }

    public boolean test(LootContext lootContext) {
        return lootContext.getRandom().nextFloat() < this.probability;
    }

    public static LootItemCondition.Builder randomChance(float f) {
        return () -> {
            return new LootItemRandomChanceCondition(f);
        };
    }

    public float probability() {
        return this.probability;
    }
}

