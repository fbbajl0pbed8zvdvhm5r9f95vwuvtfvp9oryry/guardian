package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.loot.IntRange;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;

public record TimeCheck(Optional<Long> period, IntRange value) implements LootItemCondition {
    public static final Codec<TimeCheck> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(ExtraCodecs.strictOptionalField(Codec.LONG, "period").forGetter(TimeCheck::period), IntRange.CODEC.fieldOf("value").forGetter(TimeCheck::value)).apply(instance, (BiFunction)(TimeCheck::new));
    });

    public TimeCheck(Optional<Long> optional, IntRange intRange) {
        this.period = optional;
        this.value = intRange;
    }

    public LootItemConditionType getType() {
        return LootItemConditions.TIME_CHECK;
    }

    public Set<LootContextParam<?>> getReferencedContextParams() {
        return this.value.getReferencedContextParams();
    }

    public boolean test(LootContext lootContext) {
        ServerLevel serverLevel = lootContext.getLevel();
        long l = serverLevel.getDayTime();
        if (this.period.isPresent()) {
            l %= (Long)this.period.get();
        }

        return this.value.test(lootContext, (int)l);
    }

    public static Builder time(IntRange intRange) {
        return new Builder(intRange);
    }

    public Optional<Long> period() {
        return this.period;
    }

    public IntRange value() {
        return this.value;
    }

    public static class Builder implements LootItemCondition.Builder {
        private Optional<Long> period = Optional.empty();
        private final IntRange value;

        public Builder(IntRange intRange) {
            this.value = intRange;
        }

        public Builder setPeriod(long l) {
            this.period = Optional.of(l);
            return this;
        }

        public TimeCheck build() {
            return new TimeCheck(this.period, this.value);
        }
    }
}

