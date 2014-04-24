package net.minecraft.world.biome;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerBlock__Type;
import net.minecraft.block.material.Material;
import net.minecraft.entity.living.mob.monster.SlimeEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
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
    public int getGrassColor(BlockPos var1) {
        double var2 = FOLIAGE_NOISE.getValue(var1.getX() * 0.0225, var1.getZ() * 0.0225);
        return var2 < -0.1 ? 5011004 : 6975545;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getFoliageColor(BlockPos var1) {
        return 6975545;
    }

    @Override
    public FlowerBlock__Type getRandomFlower(Random var1, BlockPos var2) {
        return FlowerBlock__Type.BLUE_ORCHID;
    }

    @Override
    public void prepareAndBuildSurfaces(World var1, Random var2, Block[] var3, byte[] var4, int var5, int var6, double var7) {
        double var9 = FOLIAGE_NOISE.getValue(var5 * 0.25, var6 * 0.25);
        if (var9 > 0.0) {
            int var11 = var5 & 15;
            int var12 = var6 & 15;
            int var13 = var3.length / 256;

            for (int var14 = 255; var14 >= 0; var14--) {
                int var15 = (var12 * 16 + var11) * var13 + var14;
                if (var3[var15] == null || var3[var15].getMaterial() != Material.AIR) {
                    if (var14 == 62 && var3[var15] != Blocks.WATER) {
                        var3[var15] = Blocks.WATER;
                        if (var9 < 0.12) {
                            var3[var15 + 1] = Blocks.LILY_PAD;
                        }
                    }
                    break;
                }
            }
        }

        this.buildSurfaces(var1, var2, var3, var4, var5, var6, var7);
    }
}

