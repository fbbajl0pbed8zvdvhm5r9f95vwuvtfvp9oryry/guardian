package net.minecraft;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.WeightedBakedModel;

@Environment(EnvType.CLIENT)
public class class_2537 {
    private List field_11340 = Lists.newArrayList();

    public class_2537 method_10427(BakedModel var1, int var2) {
        this.field_11340.add(new class_2538(var1, var2));
        return this;
    }

    public WeightedBakedModel method_10426() {
        Collections.sort(this.field_11340);
        return new WeightedBakedModel(this.field_11340);
    }

    public BakedModel method_10428() {
        return ((class_2538)this.field_11340.get(0)).field_11341;
    }
}

