package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.loot.LootContext;

public record WeatherCheck(Optional<Boolean> isRaining, Optional<Boolean> isThundering) implements LootItemCondition {
    public static final Codec<WeatherCheck> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(ExtraCodecs.strictOptionalField(Codec.BOOL, "raining").forGetter(WeatherCheck::isRaining), ExtraCodecs.strictOptionalField(Codec.BOOL, "thundering").forGetter(WeatherCheck::isThundering)).apply(instance, (BiFunction)(WeatherCheck::new));
    });

    public WeatherCheck(Optional<Boolean> optional, Optional<Boolean> optional2) {
        this.isRaining = optional;
        this.isThundering = optional2;
    }

    public LootItemConditionType getType() {
        return LootItemConditions.WEATHER_CHECK;
    }

    public boolean test(LootContext lootContext) {
        ServerLevel serverLevel = lootContext.getLevel();
        if (this.isRaining.isPresent() && (Boolean)this.isRaining.get() != serverLevel.isRaining()) {
            return false;
        } else {
            return !this.isThundering.isPresent() || (Boolean)this.isThundering.get() == serverLevel.isThundering();
        }
    }

    public static Builder weather() {
        return new Builder();
    }

    public Optional<Boolean> isRaining() {
        return this.isRaining;
    }

    public Optional<Boolean> isThundering() {
        return this.isThundering;
    }

    public static class Builder implements LootItemCondition.Builder {
        private Optional<Boolean> isRaining = Optional.empty();
        private Optional<Boolean> isThundering = Optional.empty();

        public Builder setRaining(boolean bl) {
            this.isRaining = Optional.of(bl);
            return this;
        }

        public Builder setThundering(boolean bl) {
            this.isThundering = Optional.of(bl);
            return this;
        }

        public WeatherCheck build() {
            return new WeatherCheck(this.isRaining, this.isThundering);
        }
    }
}

