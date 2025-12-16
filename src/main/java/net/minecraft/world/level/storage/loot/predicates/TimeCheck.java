package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.loot.IntRange;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;

public record TimeCheck(Optional<Long> period, IntRange value) implements LootItemCondition {
    public static final MapCodec<TimeCheck> MAP_CODEC = RecordCodecBuilder.mapCodec(
        i -> i.group(Codec.LONG.optionalFieldOf("period").forGetter(TimeCheck::period), IntRange.CODEC.fieldOf("value").forGetter(TimeCheck::value))
            .apply(i, TimeCheck::new)
    );

    @Override
    public MapCodec<TimeCheck> codec() {
        return MAP_CODEC;
    }

    @Override
    public void validate(final ValidationContext context) {
        LootItemCondition.super.validate(context);
        Validatable.validate(context, "value", this.value);
    }

    public boolean test(final LootContext context) {
        ServerLevel level = context.getLevel();
        long time = level.getDayTime();
        if (this.period.isPresent()) {
            time %= this.period.get();
        }

        return this.value.test(context, (int)time);
    }

    public static TimeCheck.Builder time(final IntRange period) {
        return new TimeCheck.Builder(period);
    }

    public static class Builder implements LootItemCondition.Builder {
        private Optional<Long> period = Optional.empty();
        private final IntRange value;

        public Builder(final IntRange value) {
            this.value = value;
        }

        public TimeCheck.Builder setPeriod(final long period) {
            this.period = Optional.of(period);
            return this;
        }

        public TimeCheck build() {
            return new TimeCheck(this.period, this.value);
        }
    }
}

