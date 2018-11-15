package net.minecraft.world.biome.layer;

import javax.annotation.Nullable;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.area.AreaFactory;
import net.minecraft.world.biome.area.LazyArea;

public class Layer {
    private final LazyArea f_7306023;

    public Layer(AreaFactory<LazyArea> areaFactory) {
        this.f_7306023 = areaFactory.make();
    }

    public Biome[] getArea(int i, int j, int k, int l, @Nullable Biome biome) {
        Biome[] biomes = new Biome[k * l];

        for (int m = 0; m < l; m++) {
            for (int n = 0; n < k; n++) {
                biomes[n + m * k] = Biome.byId(this.f_7306023.get(i + n, j + m), biome);
            }
        }

        return biomes;
    }

    public Biome m_5697353(int i, int j, @Nullable Biome biome) {
        return Biome.byId(this.f_7306023.get(i, j), biome);
    }
}

