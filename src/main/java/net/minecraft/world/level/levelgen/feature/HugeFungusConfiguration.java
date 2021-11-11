package net.minecraft.world.level.levelgen.feature;

import com.mojang.datafixers.util.Function5;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

public class HugeFungusConfiguration implements FeatureConfiguration {
    public static final Codec<HugeFungusConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(BlockState.CODEC.fieldOf("valid_base_block").forGetter((hugeFungusConfiguration) -> {
            return hugeFungusConfiguration.validBaseState;
        }), BlockState.CODEC.fieldOf("stem_state").forGetter((hugeFungusConfiguration) -> {
            return hugeFungusConfiguration.stemState;
        }), BlockState.CODEC.fieldOf("hat_state").forGetter((hugeFungusConfiguration) -> {
            return hugeFungusConfiguration.hatState;
        }), BlockState.CODEC.fieldOf("decor_state").forGetter((hugeFungusConfiguration) -> {
            return hugeFungusConfiguration.decorState;
        }), Codec.BOOL.fieldOf("planted").orElse(false).forGetter((hugeFungusConfiguration) -> {
            return hugeFungusConfiguration.planted;
        })).apply(instance, (Function5)(HugeFungusConfiguration::new));
    });
    public final BlockState validBaseState;
    public final BlockState stemState;
    public final BlockState hatState;
    public final BlockState decorState;
    public final boolean planted;

    public HugeFungusConfiguration(BlockState blockState, BlockState blockState2, BlockState blockState3, BlockState blockState4, boolean bl) {
        this.validBaseState = blockState;
        this.stemState = blockState2;
        this.hatState = blockState3;
        this.decorState = blockState4;
        this.planted = bl;
    }
}

