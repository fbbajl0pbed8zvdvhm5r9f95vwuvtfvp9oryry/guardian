package net.minecraft.util.valueproviders;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.random.WeightedEntry;

public class WeightedListInt extends IntProvider {
    public static final Codec<WeightedListInt> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(SimpleWeightedRandomList.wrappedCodec(IntProvider.CODEC).fieldOf("distribution").forGetter((weightedListInt) -> {
            return weightedListInt.distribution;
        })).apply(instance, (Function)(WeightedListInt::new));
    });
    private final SimpleWeightedRandomList<IntProvider> distribution;
    private final int minValue;
    private final int maxValue;

    public WeightedListInt(SimpleWeightedRandomList<IntProvider> simpleWeightedRandomList) {
        this.distribution = simpleWeightedRandomList;
        List<WeightedEntry.Wrapper<IntProvider>> list = simpleWeightedRandomList.unwrap();
        int i = Integer.MAX_VALUE;
        int j = Integer.MIN_VALUE;

        int l;
        for(Iterator var5 = list.iterator(); var5.hasNext(); j = Math.max(j, l)) {
            WeightedEntry.Wrapper<IntProvider> wrapper = (WeightedEntry.Wrapper)var5.next();
            int k = ((IntProvider)wrapper.getData()).getMinValue();
            l = ((IntProvider)wrapper.getData()).getMaxValue();
            i = Math.min(i, k);
        }

        this.minValue = i;
        this.maxValue = j;
    }

    public int sample(RandomSource randomSource) {
        return ((IntProvider)this.distribution.getRandomValue(randomSource).orElseThrow(IllegalStateException::new)).sample(randomSource);
    }

    public int getMinValue() {
        return this.minValue;
    }

    public int getMaxValue() {
        return this.maxValue;
    }

    public IntProviderType<?> getType() {
        return IntProviderType.WEIGHTED_LIST;
    }
}

