package net.minecraft.world.biome;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerBlock;
import net.minecraft.entity.living.mob.monster.SlimeEntity;
import net.minecraft.world.World;
import net.minecraft.world.gen.chunk.OverworldChunkGenerator;
import net.minecraft.world.gen.feature.AbstractTreeFeature;

public class SwampBiome extends Biome {
    protected SwampBiome(int var1) {
        super(var1);
        this.decorator.treeAttempts = 2;
        this.decorator.flowerAttempts = 1;
        this.decorator.deadBushAttempts = 1;
        this.decorator.mushroomAttempts = 8;
        this.decorator.sugarcaneAttempts = 10;
        this.decorator.clayPatchAttempts = 1;
        this.decorator.lilyPadAttempts = 4;
        this.decorator.sandPatchAttempts = 0;
        this.decorator.gravelPatchAttempts = 0;
        this.decorator.grassAttempts = 5;
        this.waterFogColor = 14745518;
        this.monsterEntries.add(new Biome__SpawnEntry(SlimeEntity.class, 1, 1, 1));
    }

    @Override
    public AbstractTreeFeature pickTree(Random var1) {
        return this.swampTree;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getGrassColor(int var1, int var2, int var3) {
        double var4 = FOLIAGE_NOISE.getValue(var1 * 0.0225, var3 * 0.0225);
        return var4 < -0.1 ? 5011004 : 6975545;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getFoliageColor(int var1, int var2, int var3) {
        return 6975545;
    }

    @Override
    public String getRandomFlower(Random var1, int var2, int var3, int var4) {
        return FlowerBlock.RED_TYPES[1];
    }

    @Override
    public void prepareAndBuildSurfaces(World var1, Random var2, byte[] var3, byte[] var4, int var5, int var6, double var7) {
        double var9 = FOLIAGE_NOISE.getValue(var5 * 0.25, var6 * 0.25);
        if (var9 > 0.0) {
            int var11 = var5 & 15;
            int var12 = var6 & 15;
            int var13 = var3.length / 256;

            for (int var14 = 255; var14 >= 0; var14--) {
                int var15 = (var12 * 16 + var11) * var13 + var14;
                if (var3[var15] != 0) {
                    if (var14 == 62 && Block.byId(var3[var15]) != Blocks.WATER) {
                        var3[var15] = OverworldChunkGenerator.getBlockId(Blocks.WATER);
                        if (var9 < 0.12) {
                            var3[var15 + 1] = OverworldChunkGenerator.getBlockId(Blocks.LILY_PAD);
                        }
                    }
                    break;
                }
            }
        }

        this.buildSurfaces(var1, var2, var3, var4, var5, var6, var7);
    }
}

