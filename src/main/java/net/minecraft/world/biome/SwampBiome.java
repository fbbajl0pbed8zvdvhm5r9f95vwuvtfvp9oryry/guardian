package net.minecraft.world.biome;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerBlock;
import net.minecraft.block.material.Material;
import net.minecraft.entity.SpawnEntry;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.FoliageFeature;

public class SwampBiome extends Biome {
    protected SwampBiome(int var1) {
        super(var1);
        this.biomeDecorator.treesPerChunk = 2;
        this.biomeDecorator.flowersPerChunk = 1;
        this.biomeDecorator.deadBushesPerChunk = 1;
        this.biomeDecorator.mushroomsPerChunk = 8;
        this.biomeDecorator.sugarcanePerChunk = 10;
        this.biomeDecorator.clayPerChunk = 1;
        this.biomeDecorator.lilyPadsPerChunk = 4;
        this.biomeDecorator.sandDisksPerChunk = 0;
        this.biomeDecorator.gravelDisksPerChunk = 0;
        this.biomeDecorator.grassPerChunk = 5;
        this.waterColor = 14745518;
        this.monsterEntries.add(new SpawnEntry(SlimeEntity.class, 1, 1, 1));
    }

    @Override
    public FoliageFeature method_3822(Random var1) {
        return this.OAK_TREE_FEATURE;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_6425(int var1, int var2, int var3) {
        double var4 = FOLIAGE_NOISE.noise(var1 * 0.0225, var3 * 0.0225);
        return var4 < -0.1 ? 5011004 : 6975545;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_6427(int var1, int var2, int var3) {
        return 6975545;
    }

    @Override
    public String method_6423(Random var1, int var2, int var3, int var4) {
        return FlowerBlock.field_7457[1];
    }

    @Override
    public void method_6420(World var1, Random var2, Block[] var3, byte[] var4, int var5, int var6, double var7) {
        double var9 = FOLIAGE_NOISE.noise(var5 * 0.25, var6 * 0.25);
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

        this.method_6426(var1, var2, var3, var4, var5, var6, var7);
    }
}

