package net.minecraft.world.biome.layer;

import javax.annotation.Nullable;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.area.AreaFactory;
import net.minecraft.world.biome.area.LazyArea;
import net.minecraft.world.biome.area.ParentArea;

public class Layer {
    private final AreaFactory<LazyArea> area;

    public Layer(AreaFactory<LazyArea> areaFactory) {
        this.area = areaFactory;
    }

    public Biome[] getArea(int i, int j, int k, int l, @Nullable Biome biome) {
        ParentArea parentArea = new ParentArea(i, j, k, l);
        LazyArea lazyArea = this.area.make(parentArea);
        Biome[] biomes = new Biome[k * l];

        for (int m = 0; m < l; m++) {
            for (int n = 0; n < k; n++) {
                biomes[n + m * k] = Biome.byId(lazyArea.get(n, m), biome);
            }
        }

        return biomes;
    }
}

