package net.minecraft.world.biome;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.monster.SlimeEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.BlockStateStorage;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.FossilFeature;

public class SwampBiome extends Biome {
    protected static final BlockState f_25361214 = Blocks.LILY_PAD.defaultState();

    protected SwampBiome(Biome.Settings settings) {
        super(settings);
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
        this.monsterEntries.add(new Biome.SpawnEntry(SlimeEntity.class, 1, 1, 1));
    }

    @Override
    public AbstractTreeFeature pickTree(Random random) {
        return SWAMP_TREE;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getGrassColor(BlockPos blockPos) {
        double d = FOLIAGE_NOISE.getValue(blockPos.getX() * 0.0225, blockPos.getZ() * 0.0225);
        return d < -0.1 ? 5011004 : 6975545;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getFoliageColor(BlockPos blockPos) {
        return 6975545;
    }

    @Override
    public FlowerBlock.Type getRandomFlower(Random random, BlockPos blockPos) {
        return FlowerBlock.Type.BLUE_ORCHID;
    }

    @Override
    public void prepareAndBuildSurfaces(World world, Random random, BlockStateStorage blockStateStorage, int i, int j, double d) {
        double e = FOLIAGE_NOISE.getValue(i * 0.25, j * 0.25);
        if (e > 0.0) {
            int k = i & 15;
            int l = j & 15;

            for (int m = 255; m >= 0; m--) {
                if (blockStateStorage.get(l, m, k).getMaterial() != Material.AIR) {
                    if (m == 62 && blockStateStorage.get(l, m, k).getBlock() != Blocks.WATER) {
                        blockStateStorage.set(l, m, k, WATER);
                        if (e < 0.12) {
                            blockStateStorage.set(l, m + 1, k, f_25361214);
                        }
                    }
                    break;
                }
            }
        }

        this.buildSurfaces(world, random, blockStateStorage, i, j, d);
    }

    @Override
    public void decorate(World world, Random random, BlockPos blockPos) {
        super.decorate(world, random, blockPos);
        if (random.nextInt(64) == 0) {
            new FossilFeature().place(world, random, blockPos);
        }
    }
}

