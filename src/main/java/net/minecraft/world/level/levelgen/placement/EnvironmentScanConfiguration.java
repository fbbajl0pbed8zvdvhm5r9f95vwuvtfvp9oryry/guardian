package net.minecraft.world.level.levelgen.placement;

import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.configurations.DecoratorConfiguration;

public record EnvironmentScanConfiguration(Direction directionOfSearch, BlockPredicate targetCondition, int maxSteps) implements DecoratorConfiguration {
    public static final Codec<EnvironmentScanConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Direction.VERTICAL_CODEC.fieldOf("direction_of_search").forGetter(EnvironmentScanConfiguration::directionOfSearch), BlockPredicate.CODEC.fieldOf("target_condition").forGetter(EnvironmentScanConfiguration::targetCondition), Codec.intRange(1, 32).fieldOf("max_steps").forGetter(EnvironmentScanConfiguration::maxSteps)).apply(instance, (Function3)(EnvironmentScanConfiguration::new));
    });

    public EnvironmentScanConfiguration(Direction direction, BlockPredicate blockPredicate, int i) {
        this.directionOfSearch = direction;
        this.targetCondition = blockPredicate;
        this.maxSteps = i;
    }

    public Direction directionOfSearch() {
        return this.directionOfSearch;
    }

    public BlockPredicate targetCondition() {
        return this.targetCondition;
    }

    public int maxSteps() {
        return this.maxSteps;
    }
}

