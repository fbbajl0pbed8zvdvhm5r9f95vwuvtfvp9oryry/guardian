package net.minecraft.world.biome;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.color.world.FoliageColors;
import net.minecraft.client.color.world.GrassColors;
import net.minecraft.entity.SpawnEntry;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.world.gen.feature.Feature;

public class SwampBiome extends Biome {
    protected SwampBiome(int var1) {
        super(var1);
        this.biomeDecorator.treesPerChunk = 2;
        this.biomeDecorator.flowersPerChunk = -999;
        this.biomeDecorator.deadBushesPerChunk = 1;
        this.biomeDecorator.mushroomsPerChunk = 8;
        this.biomeDecorator.sugarcanePerChunk = 10;
        this.biomeDecorator.clayPerChunk = 1;
        this.biomeDecorator.lilyPadsPerChunk = 4;
        this.waterColor = 14745518;
        this.monsterEntries.add(new SpawnEntry(SlimeEntity.class, 1, 1, 1));
    }

    @Override
    public Feature method_3822(Random var1) {
        return this.OAK_TREE_FEATURE;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getGrassColor() {
        double var1 = this.getTemperatureValue();
        double var3 = this.getRainfall();
        return ((GrassColors.getColor(var1, var3) & 16711422) + 5115470) / 2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getFoliageColor() {
        double var1 = this.getTemperatureValue();
        double var3 = this.getRainfall();
        return ((FoliageColors.getColor(var1, var3) & 16711422) + 5115470) / 2;
    }
}

