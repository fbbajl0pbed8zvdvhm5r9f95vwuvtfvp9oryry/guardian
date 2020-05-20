package net.minecraft.world.level.levelgen.feature.featuresize;

import com.mojang.datafixers.util.Function6;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.OptionalInt;

public class ThreeLayersFeatureSize extends FeatureSize {
    public static final Codec<ThreeLayersFeatureSize> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.INT.fieldOf("limit").withDefault((int)1).forGetter((threeLayersFeatureSize) -> {
            return threeLayersFeatureSize.limit;
        }), Codec.INT.fieldOf("upper_limit").withDefault((int)1).forGetter((threeLayersFeatureSize) -> {
            return threeLayersFeatureSize.upperLimit;
        }), Codec.INT.fieldOf("lower_size").withDefault((int)0).forGetter((threeLayersFeatureSize) -> {
            return threeLayersFeatureSize.lowerSize;
        }), Codec.INT.fieldOf("middle_size").withDefault((int)1).forGetter((threeLayersFeatureSize) -> {
            return threeLayersFeatureSize.middleSize;
        }), Codec.INT.fieldOf("upper_size").withDefault((int)1).forGetter((threeLayersFeatureSize) -> {
            return threeLayersFeatureSize.upperSize;
        }), minClippedHeightCodec()).apply(instance, (Function6)(ThreeLayersFeatureSize::new));
    });
    private final int limit;
    private final int upperLimit;
    private final int lowerSize;
    private final int middleSize;
    private final int upperSize;

    public ThreeLayersFeatureSize(int i, int j, int k, int l, int m, OptionalInt optionalInt) {
        super(optionalInt);
        this.limit = i;
        this.upperLimit = j;
        this.lowerSize = k;
        this.middleSize = l;
        this.upperSize = m;
    }

    protected FeatureSizeType<?> type() {
        return FeatureSizeType.THREE_LAYERS_FEATURE_SIZE;
    }

    public int getSizeAtHeight(int i, int j) {
        if (j < this.limit) {
            return this.lowerSize;
        } else {
            return j >= i - this.upperLimit ? this.upperSize : this.middleSize;
        }
    }
}

