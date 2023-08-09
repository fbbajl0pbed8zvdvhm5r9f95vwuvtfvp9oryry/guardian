package net.minecraft.world.level.storage.loot.predicates;

import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Set;
import java.util.function.BiFunction;
import net.minecraft.world.level.storage.loot.IntRange;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;

public record ValueCheckCondition(NumberProvider provider, IntRange range) implements LootItemCondition {
    public static final Codec<ValueCheckCondition> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(NumberProviders.CODEC.fieldOf("value").forGetter(ValueCheckCondition::provider), IntRange.CODEC.fieldOf("range").forGetter(ValueCheckCondition::range)).apply(instance, (BiFunction)(ValueCheckCondition::new));
    });

    public ValueCheckCondition(NumberProvider numberProvider, IntRange intRange) {
        this.provider = numberProvider;
        this.range = intRange;
    }

    public LootItemConditionType getType() {
        return LootItemConditions.VALUE_CHECK;
    }

    public Set<LootContextParam<?>> getReferencedContextParams() {
        return Sets.union(this.provider.getReferencedContextParams(), this.range.getReferencedContextParams());
    }

    public boolean test(LootContext lootContext) {
        return this.range.test(lootContext, this.provider.getInt(lootContext));
    }

    public static LootItemCondition.Builder hasValue(NumberProvider numberProvider, IntRange intRange) {
        return () -> {
            return new ValueCheckCondition(numberProvider, intRange);
        };
    }

    public NumberProvider provider() {
        return this.provider;
    }

    public IntRange range() {
        return this.range;
    }
}

