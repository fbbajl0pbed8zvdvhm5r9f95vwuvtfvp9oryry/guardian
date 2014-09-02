package net.minecraft.world.biome;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2185;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.SpawnEntry;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkBlockStateStorage;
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
    public int getGrassColor(BlockPos var1) {
        double var2 = FOLIAGE_NOISE.noise(var1.getX() * 0.0225, var1.getZ() * 0.0225);
        return var2 < -0.1 ? 5011004 : 6975545;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getFoliageColor(BlockPos var1) {
        return 6975545;
    }

    @Override
    public class_2185 method_8589(Random var1, BlockPos var2) {
        return class_2185.BLUE_ORCHID;
    }

    @Override
    public void method_6420(World var1, Random var2, ChunkBlockStateStorage var3, int var4, int var5, double var6) {
        double var8 = FOLIAGE_NOISE.noise(var4 * 0.25, var5 * 0.25);
        if (var8 > 0.0) {
            int var10 = var4 & 15;
            int var11 = var5 & 15;

            for (int var12 = 255; var12 >= 0; var12--) {
                if (var3.get(var11, var12, var10).getBlock().getMaterial() != Material.AIR) {
                    if (var12 == 62 && var3.get(var11, var12, var10).getBlock() != Blocks.WATER) {
                        var3.set(var11, var12, var10, Blocks.WATER.getDefaultState());
                        if (var8 < 0.12) {
                            var3.set(var11, var12 + 1, var10, Blocks.LILY_PAD.getDefaultState());
                        }
                    }
                    break;
                }
            }
        }

        this.method_8590(var1, var2, var3, var4, var5, var6);
    }
}

