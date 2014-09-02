package net.minecraft;

import com.google.common.collect.ComparisonChain;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.util.collection.Weight;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
class class_2538 extends Weight implements Comparable {
    protected final BakedModel field_11341;

    public class_2538(BakedModel var1, int var2) {
        super(var2);
        this.field_11341 = var1;
    }

    public int compareTo(class_2538 var1) {
        return ComparisonChain.start().compare(var1.weight, this.weight).compare(this.method_10429(), var1.method_10429()).result();
    }

    protected int method_10429() {
        int var1 = this.field_11341.getQuads().size();

        for (Direction var5 : Direction.values()) {
            var1 += this.field_11341.getByDirection(var5).size();
        }

        return var1;
    }

    @Override
    public String toString() {
        return "MyWeighedRandomItem{weight=" + this.weight + ", model=" + this.field_11341 + '}';
    }
}

