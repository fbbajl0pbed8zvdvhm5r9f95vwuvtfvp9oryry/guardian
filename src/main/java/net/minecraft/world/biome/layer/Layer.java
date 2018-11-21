package net.minecraft.world.biome.layer;

import net.minecraft.SharedConstants;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.area.AreaFactory;
import net.minecraft.world.biome.area.LazyArea;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Layer {
    private static final Logger f_2735483 = LogManager.getLogger();
    private final LazyArea f_7306023;

    public Layer(AreaFactory<LazyArea> areaFactory) {
        this.f_7306023 = areaFactory.make();
    }

    public Biome[] getArea(int i, int j, int k, int l) {
        Biome[] biomes = new Biome[k * l];

        for (int m = 0; m < l; m++) {
            for (int n = 0; n < k; n++) {
                int o = this.f_7306023.get(i + n, j + m);
                Biome biome = this.m_3463359(o);
                biomes[n + m * k] = biome;
            }
        }

        return biomes;
    }

    private Biome m_3463359(int i) {
        Biome biome = Registry.BIOME.get(i);
        if (biome == null) {
            if (SharedConstants.isDevelopment) {
                throw new IllegalStateException("Unknown biome id: " + i);
            }

            f_2735483.warn("Unknown biome id: ", i);
            return Biomes.DEFAULT;
        } else {
            return biome;
        }
    }

    public Biome m_5697353(int i, int j) {
        return this.m_3463359(this.f_7306023.get(i, j));
    }
}

