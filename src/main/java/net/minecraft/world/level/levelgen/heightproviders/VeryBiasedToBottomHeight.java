package net.minecraft.world.level.levelgen.heightproviders;

import com.mojang.datafixers.util.Function3;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import org.slf4j.Logger;

public class VeryBiasedToBottomHeight extends HeightProvider {
    public static final Codec<VeryBiasedToBottomHeight> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(VerticalAnchor.CODEC.fieldOf("min_inclusive").forGetter((veryBiasedToBottomHeight) -> {
            return veryBiasedToBottomHeight.minInclusive;
        }), VerticalAnchor.CODEC.fieldOf("max_inclusive").forGetter((veryBiasedToBottomHeight) -> {
            return veryBiasedToBottomHeight.maxInclusive;
        }), Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("inner", 1).forGetter((veryBiasedToBottomHeight) -> {
            return veryBiasedToBottomHeight.inner;
        })).apply(instance, (Function3)(VeryBiasedToBottomHeight::new));
    });
    private static final Logger LOGGER = LogUtils.getLogger();
    private final VerticalAnchor minInclusive;
    private final VerticalAnchor maxInclusive;
    private final int inner;

    private VeryBiasedToBottomHeight(VerticalAnchor verticalAnchor, VerticalAnchor verticalAnchor2, int i) {
        this.minInclusive = verticalAnchor;
        this.maxInclusive = verticalAnchor2;
        this.inner = i;
    }

    public static VeryBiasedToBottomHeight of(VerticalAnchor verticalAnchor, VerticalAnchor verticalAnchor2, int i) {
        return new VeryBiasedToBottomHeight(verticalAnchor, verticalAnchor2, i);
    }

    public int sample(RandomSource randomSource, WorldGenerationContext worldGenerationContext) {
        int i = this.minInclusive.resolveY(worldGenerationContext);
        int j = this.maxInclusive.resolveY(worldGenerationContext);
        if (j - i - this.inner + 1 <= 0) {
            LOGGER.warn((String)"Empty height range: {}", (Object)this);
            return i;
        } else {
            int k = Mth.nextInt(randomSource, i + this.inner, j);
            int l = Mth.nextInt(randomSource, i, k - 1);
            return Mth.nextInt(randomSource, i, l - 1 + this.inner);
        }
    }

    public HeightProviderType<?> getType() {
        return HeightProviderType.VERY_BIASED_TO_BOTTOM;
    }

    public String toString() {
        return "biased[" + this.minInclusive + "-" + this.maxInclusive + " inner: " + this.inner + "]";
    }
}

