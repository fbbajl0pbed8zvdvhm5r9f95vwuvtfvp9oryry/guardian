package net.minecraft.world.biome;

import com.google.common.collect.Lists;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkBlockStateStorage;
import net.minecraft.world.gen.feature.FoliageFeature;

public class MutatedBiome extends Biome {
    protected Biome original;

    public MutatedBiome(int var1, Biome var2) {
        super(var1);
        this.original = var2;
        this.seedModifier(var2.field_4661, true);
        this.name = var2.name + " M";
        this.topBlock = var2.topBlock;
        this.baseBlock = var2.baseBlock;
        this.field_4619 = var2.field_4619;
        this.depth = var2.depth;
        this.variationModifier = var2.variationModifier;
        this.temperature = var2.temperature;
        this.downfall = var2.downfall;
        this.waterColor = var2.waterColor;
        this.mutated = var2.mutated;
        this.field_4635 = var2.field_4635;
        this.passiveEntries = Lists.newArrayList(var2.passiveEntries);
        this.monsterEntries = Lists.newArrayList(var2.monsterEntries);
        this.flyingEntries = Lists.newArrayList(var2.flyingEntries);
        this.waterEntries = Lists.newArrayList(var2.waterEntries);
        this.temperature = var2.temperature;
        this.downfall = var2.downfall;
        this.depth = var2.depth + 0.1F;
        this.variationModifier = var2.variationModifier + 0.2F;
    }

    @Override
    public void decorate(World var1, Random var2, BlockPos var3) {
        this.original.biomeDecorator.decorate(var1, var2, this, var3);
    }

    @Override
    public void method_6420(World var1, Random var2, ChunkBlockStateStorage var3, int var4, int var5, double var6) {
        this.original.method_6420(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public float getMaxSpawnLimit() {
        return this.original.getMaxSpawnLimit();
    }

    @Override
    public FoliageFeature method_3822(Random var1) {
        return this.original.method_3822(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getFoliageColor(BlockPos var1) {
        return this.original.getFoliageColor(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getGrassColor(BlockPos var1) {
        return this.original.getGrassColor(var1);
    }

    @Override
    public Class asClass() {
        return this.original.asClass();
    }

    @Override
    public boolean method_6421(Biome var1) {
        return this.original.method_6421(var1);
    }

    @Override
    public class_1743 method_6432() {
        return this.original.method_6432();
    }
}

