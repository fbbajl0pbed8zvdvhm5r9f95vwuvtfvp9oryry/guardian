package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.util.Function6;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public class GeodeBlockSettings {
    public final BlockStateProvider fillingProvider;
    public final BlockStateProvider innerLayerProvider;
    public final BlockStateProvider alternateInnerLayerProvider;
    public final BlockStateProvider middleLayerProvider;
    public final BlockStateProvider outerLayerProvider;
    public final List<BlockState> innerPlacements;
    public static final Codec<GeodeBlockSettings> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(BlockStateProvider.CODEC.fieldOf("filling_provider").forGetter((geodeBlockSettings) -> {
            return geodeBlockSettings.fillingProvider;
        }), BlockStateProvider.CODEC.fieldOf("inner_layer_provider").forGetter((geodeBlockSettings) -> {
            return geodeBlockSettings.innerLayerProvider;
        }), BlockStateProvider.CODEC.fieldOf("alternate_inner_layer_provider").forGetter((geodeBlockSettings) -> {
            return geodeBlockSettings.alternateInnerLayerProvider;
        }), BlockStateProvider.CODEC.fieldOf("middle_layer_provider").forGetter((geodeBlockSettings) -> {
            return geodeBlockSettings.middleLayerProvider;
        }), BlockStateProvider.CODEC.fieldOf("outer_layer_provider").forGetter((geodeBlockSettings) -> {
            return geodeBlockSettings.outerLayerProvider;
        }), BlockState.CODEC.listOf().flatXmap(ExtraCodecs.nonEmptyListCheck(), ExtraCodecs.nonEmptyListCheck()).fieldOf("inner_placements").forGetter((geodeBlockSettings) -> {
            return geodeBlockSettings.innerPlacements;
        })).apply(instance, (Function6)(GeodeBlockSettings::new));
    });

    public GeodeBlockSettings(BlockStateProvider blockStateProvider, BlockStateProvider blockStateProvider2, BlockStateProvider blockStateProvider3, BlockStateProvider blockStateProvider4, BlockStateProvider blockStateProvider5, List<BlockState> list) {
        this.fillingProvider = blockStateProvider;
        this.innerLayerProvider = blockStateProvider2;
        this.alternateInnerLayerProvider = blockStateProvider3;
        this.middleLayerProvider = blockStateProvider4;
        this.outerLayerProvider = blockStateProvider5;
        this.innerPlacements = list;
    }
}

