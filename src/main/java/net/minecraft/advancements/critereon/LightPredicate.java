package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ExtraCodecs;

public record LightPredicate(MinMaxBounds.Ints composite) {
    public static final Codec<LightPredicate> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(ExtraCodecs.strictOptionalField(MinMaxBounds.Ints.CODEC, "light", MinMaxBounds.Ints.ANY).forGetter(LightPredicate::composite)).apply(instance, (Function)(LightPredicate::new));
    });

    public LightPredicate(MinMaxBounds.Ints ints) {
        this.composite = ints;
    }

    static Optional<LightPredicate> of(MinMaxBounds.Ints ints) {
        return ints.isAny() ? Optional.empty() : Optional.of(new LightPredicate(ints));
    }

    public boolean matches(ServerLevel serverLevel, BlockPos blockPos) {
        if (!serverLevel.isLoaded(blockPos)) {
            return false;
        } else {
            return this.composite.matches(serverLevel.getMaxLocalRawBrightness(blockPos));
        }
    }

    public MinMaxBounds.Ints composite() {
        return this.composite;
    }

    public static class Builder {
        private MinMaxBounds.Ints composite;

        public Builder() {
            this.composite = MinMaxBounds.Ints.ANY;
        }

        public static Builder light() {
            return new Builder();
        }

        public Builder setComposite(MinMaxBounds.Ints ints) {
            this.composite = ints;
            return this;
        }

        public Optional<LightPredicate> build() {
            return LightPredicate.of(this.composite);
        }
    }
}

