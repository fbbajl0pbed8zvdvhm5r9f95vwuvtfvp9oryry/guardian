package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function5;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Direction;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public class GrowingPlantConfiguration implements FeatureConfiguration {
    public static final Codec<GrowingPlantConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(SimpleWeightedRandomList.wrappedCodec(IntProvider.CODEC).fieldOf("height_distribution").forGetter((growingPlantConfiguration) -> {
            return growingPlantConfiguration.heightDistribution;
        }), Direction.CODEC.fieldOf("direction").forGetter((growingPlantConfiguration) -> {
            return growingPlantConfiguration.direction;
        }), BlockStateProvider.CODEC.fieldOf("body_provider").forGetter((growingPlantConfiguration) -> {
            return growingPlantConfiguration.bodyProvider;
        }), BlockStateProvider.CODEC.fieldOf("head_provider").forGetter((growingPlantConfiguration) -> {
            return growingPlantConfiguration.headProvider;
        }), Codec.BOOL.fieldOf("allow_water").forGetter((growingPlantConfiguration) -> {
            return growingPlantConfiguration.allowWater;
        })).apply(instance, (Function5)(GrowingPlantConfiguration::new));
    });
    public final SimpleWeightedRandomList<IntProvider> heightDistribution;
    public final Direction direction;
    public final BlockStateProvider bodyProvider;
    public final BlockStateProvider headProvider;
    public final boolean allowWater;

    public GrowingPlantConfiguration(SimpleWeightedRandomList<IntProvider> simpleWeightedRandomList, Direction direction, BlockStateProvider blockStateProvider, BlockStateProvider blockStateProvider2, boolean bl) {
        this.heightDistribution = simpleWeightedRandomList;
        this.direction = direction;
        this.bodyProvider = blockStateProvider;
        this.headProvider = blockStateProvider2;
        this.allowWater = bl;
    }
}

