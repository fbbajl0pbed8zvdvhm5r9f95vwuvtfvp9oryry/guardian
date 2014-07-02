package net.minecraft.client.resource.model;

import com.google.common.collect.ComparisonChain;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.WeightedPicker__Entry;

@Environment(EnvType.CLIENT)
class WeightedBakedModel__ModelEntry extends WeightedPicker__Entry implements Comparable {
    protected final BakedModel model;

    public WeightedBakedModel__ModelEntry(BakedModel var1, int var2) {
        super(var2);
        this.model = var1;
    }

    public int compareTo(WeightedBakedModel__ModelEntry var1) {
        return ComparisonChain.start().compare(this.weight, var1.weight).result();
    }
}

