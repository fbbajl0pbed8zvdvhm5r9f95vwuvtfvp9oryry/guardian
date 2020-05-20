package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function4;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;

public class SimpleBlockConfiguration implements FeatureConfiguration {
    public static final Codec<SimpleBlockConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(BlockState.CODEC.fieldOf("to_place").forGetter((simpleBlockConfiguration) -> {
            return simpleBlockConfiguration.toPlace;
        }), BlockState.CODEC.listOf().fieldOf("place_on").forGetter((simpleBlockConfiguration) -> {
            return simpleBlockConfiguration.placeOn;
        }), BlockState.CODEC.listOf().fieldOf("place_in").forGetter((simpleBlockConfiguration) -> {
            return simpleBlockConfiguration.placeIn;
        }), BlockState.CODEC.listOf().fieldOf("place_under").forGetter((simpleBlockConfiguration) -> {
            return simpleBlockConfiguration.placeUnder;
        })).apply(instance, (Function4)(SimpleBlockConfiguration::new));
    });
    public final BlockState toPlace;
    public final List<BlockState> placeOn;
    public final List<BlockState> placeIn;
    public final List<BlockState> placeUnder;

    public SimpleBlockConfiguration(BlockState blockState, List<BlockState> list, List<BlockState> list2, List<BlockState> list3) {
        this.toPlace = blockState;
        this.placeOn = list;
        this.placeIn = list2;
        this.placeUnder = list3;
    }
}

