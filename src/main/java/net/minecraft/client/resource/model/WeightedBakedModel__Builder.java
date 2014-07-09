package net.minecraft.client.resource.model;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class WeightedBakedModel__Builder {
    private List entries = Lists.newArrayList();

    public WeightedBakedModel__Builder add(BakedModel var1, int var2) {
        this.entries.add(new WeightedBakedModel__ModelEntry(var1, var2));
        return this;
    }

    public WeightedBakedModel build() {
        Collections.sort(this.entries);
        return new WeightedBakedModel(this.entries);
    }

    public BakedModel first() {
        return ((WeightedBakedModel__ModelEntry)this.entries.get(0)).model;
    }
}

