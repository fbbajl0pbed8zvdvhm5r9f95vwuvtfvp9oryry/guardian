package net.minecraft.world.level.levelgen.feature.featuresize;

import com.mojang.datafixers.util.Function4;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.OptionalInt;

public class TwoLayersFeatureSize extends FeatureSize {
    public static final Codec<TwoLayersFeatureSize> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.intRange(0, 81).fieldOf("limit").orElse(1).forGetter((twoLayersFeatureSize) -> {
            return twoLayersFeatureSize.limit;
        }), Codec.intRange(0, 16).fieldOf("lower_size").orElse(0).forGetter((twoLayersFeatureSize) -> {
            return twoLayersFeatureSize.lowerSize;
        }), Codec.intRange(0, 16).fieldOf("upper_size").orElse(1).forGetter((twoLayersFeatureSize) -> {
            return twoLayersFeatureSize.upperSize;
        }), minClippedHeightCodec()).apply(instance, (Function4)(TwoLayersFeatureSize::new));
    });
    private final int limit;
    private final int lowerSize;
    private final int upperSize;

    public TwoLayersFeatureSize(int i, int j, int k) {
        this(i, j, k, OptionalInt.empty());
    }

    public TwoLayersFeatureSize(int i, int j, int k, OptionalInt optionalInt) {
        super(optionalInt);
        this.limit = i;
        this.lowerSize = j;
        this.upperSize = k;
    }

    protected FeatureSizeType<?> type() {
        return FeatureSizeType.TWO_LAYERS_FEATURE_SIZE;
    }

    public int getSizeAtHeight(int i, int j) {
        return j < this.limit ? this.lowerSize : this.upperSize;
    }
}

