package net.minecraft.world.biome.layer;

import javax.annotation.Nullable;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.area.AreaFactory;
import net.minecraft.world.biome.area.LazyArea;

public class Layer {
    private final LazyArea f_69501052;

    public Layer(AreaFactory<LazyArea> areaFactory) {
        this.f_69501052 = areaFactory.make();
    }

    public Biome[] getArea(int i, int j, int k, int l, @Nullable Biome biome) {
        Biome[] biomes = new Biome[k * l];

        for (int m = 0; m < l; m++) {
            for (int n = 0; n < k; n++) {
                biomes[n + m * k] = Biome.byId(this.f_69501052.get(i + n, j + m), biome);
            }
        }

        return biomes;
    }

    public Biome m_99192961(int i, int j, @Nullable Biome biome) {
        return Biome.byId(this.f_69501052.get(i, j), biome);
    }
}

