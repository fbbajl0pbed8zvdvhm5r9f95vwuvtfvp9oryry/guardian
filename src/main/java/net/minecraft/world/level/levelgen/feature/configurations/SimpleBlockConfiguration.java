package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public record SimpleBlockConfiguration(BlockStateProvider toPlace) implements FeatureConfiguration {
    public static final Codec<SimpleBlockConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(BlockStateProvider.CODEC.fieldOf("to_place").forGetter((simpleBlockConfiguration) -> {
            return simpleBlockConfiguration.toPlace;
        })).apply(instance, (Function)(SimpleBlockConfiguration::new));
    });

    public SimpleBlockConfiguration(BlockStateProvider blockStateProvider) {
        this.toPlace = blockStateProvider;
    }

    public BlockStateProvider toPlace() {
        return this.toPlace;
    }
}

