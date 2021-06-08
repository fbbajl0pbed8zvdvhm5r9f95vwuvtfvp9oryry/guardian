package net.minecraft.world.level.levelgen;

import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.levelgen.feature.configurations.CountConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.NoneDecoratorConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RangeDecoratorConfiguration;
import net.minecraft.world.level.levelgen.heightproviders.TrapezoidHeight;
import net.minecraft.world.level.levelgen.heightproviders.UniformHeight;
import net.minecraft.world.level.levelgen.placement.ChanceDecoratorConfiguration;
import net.minecraft.world.level.levelgen.placement.ConfiguredDecorator;
import net.minecraft.world.level.levelgen.placement.FeatureDecorator;

public interface Decoratable<R> {
    R decorated(ConfiguredDecorator<?> decorator);

    default R rarity(int chance) {
        return this.decorated(FeatureDecorator.CHANCE.configured(new ChanceDecoratorConfiguration(chance)));
    }

    default R count(IntProvider count) {
        return this.decorated(FeatureDecorator.COUNT.configured(new CountConfiguration(count)));
    }

    default R count(int amount) {
        return this.count(ConstantInt.of(amount));
    }

    default R countRandom(int max) {
        return this.count(UniformInt.of(0, max));
    }

    default R rangeUniform(VerticalAnchor minInclusive, VerticalAnchor maxInclusive) {
        return this.range(new RangeDecoratorConfiguration(UniformHeight.of(minInclusive, maxInclusive)));
    }

    default R rangeTriangle(VerticalAnchor minInclusive, VerticalAnchor maxInclusive) {
        return this.range(new RangeDecoratorConfiguration(TrapezoidHeight.of(minInclusive, maxInclusive)));
    }

    default R range(RangeDecoratorConfiguration config) {
        return this.decorated(FeatureDecorator.RANGE.configured(config));
    }

    default R squared() {
        return this.decorated(FeatureDecorator.SQUARE.configured(NoneDecoratorConfiguration.INSTANCE));
    }
}

