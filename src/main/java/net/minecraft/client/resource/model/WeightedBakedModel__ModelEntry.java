package net.minecraft.client.resource.model;

import com.google.common.collect.ComparisonChain;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.WeightedPicker__Entry;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
class WeightedBakedModel__ModelEntry extends WeightedPicker__Entry implements Comparable {
    protected final BakedModel model;

    public WeightedBakedModel__ModelEntry(BakedModel var1, int var2) {
        super(var2);
        this.model = var1;
    }

    public int compareTo(WeightedBakedModel__ModelEntry var1) {
        return ComparisonChain.start().compare(var1.weight, this.weight).compare(this.size(), var1.size()).result();
    }

    protected int size() {
        int var1 = this.model.getQuads(null).size();

        for (Direction var5 : Direction.values()) {
            var1 += this.model.getQuads(var5).size();
        }

        return var1;
    }

    @Override
    public String toString() {
        return "MyWeighedRandomItem{weight=" + this.weight + ", model=" + this.model + '}';
    }
}

