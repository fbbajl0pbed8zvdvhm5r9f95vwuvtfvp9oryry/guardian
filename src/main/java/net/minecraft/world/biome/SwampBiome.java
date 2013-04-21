package net.minecraft.world.biome;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.world.color.FoliageColors;
import net.minecraft.client.world.color.GrassColors;
import net.minecraft.entity.living.mob.monster.SlimeEntity;
import net.minecraft.world.gen.feature.Feature;

public class SwampBiome extends Biome {
    protected SwampBiome(int var1) {
        super(var1);
        this.decorator.treeAttempts = 2;
        this.decorator.flowerAttempts = -999;
        this.decorator.deadBushAttempts = 1;
        this.decorator.mushroomAttempts = 8;
        this.decorator.sugarcaneAttempts = 10;
        this.decorator.clayPatchAttempts = 1;
        this.decorator.lilyPadAttempts = 4;
        this.waterFogColor = 14745518;
        this.monsterEntries.add(new Biome__SpawnEntry(SlimeEntity.class, 1, 1, 1));
    }

    @Override
    public Feature pickTree(Random var1) {
        return this.swampTree;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getGrassColor() {
        double var1 = this.getTemperature();
        double var3 = this.getDownfall();
        return ((GrassColors.getColor(var1, var3) & 16711422) + 5115470) / 2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getFoliageColor() {
        double var1 = this.getTemperature();
        double var3 = this.getDownfall();
        return ((FoliageColors.get(var1, var3) & 16711422) + 5115470) / 2;
    }
}

