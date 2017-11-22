package net.minecraft.world.biome;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.passive.animal.RabbitEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.BirchTreeFeature;
import net.minecraft.world.gen.feature.DarkOakTreeFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.HugeBrownMushroomFeature;
import net.minecraft.world.gen.feature.HugeRedMushroomFeature;

public class ForestBiome extends Biome {
    private static final Block[] FLOWERS = new Block[]{
        Blocks.POPPY,
        Blocks.POPPY,
        Blocks.ALLIUM,
        Blocks.AZURE_BLUET,
        Blocks.RED_TULIP,
        Blocks.ORANGE_TULIP,
        Blocks.WHITE_TULIP,
        Blocks.PINK_TULIP,
        Blocks.OXEYE_DAISY
    };
    protected static final BirchTreeFeature TALL_BIRCH_TREE = new BirchTreeFeature(false, true);
    protected static final BirchTreeFeature BIRCH_TREE = new BirchTreeFeature(false, false);
    protected static final DarkOakTreeFeature DARK_OAK_TREE = new DarkOakTreeFeature(false);
    private final ForestBiome.Variant variant;

    public ForestBiome(ForestBiome.Variant variant, Biome.Settings settings) {
        super(settings);
        this.variant = variant;
        this.decorator.treeAttempts = 10;
        this.decorator.grassAttempts = 2;
        if (this.variant == ForestBiome.Variant.FLOWER) {
            this.decorator.treeAttempts = 6;
            this.decorator.flowerAttempts = 100;
            this.decorator.grassAttempts = 1;
            this.passiveEntries.add(new Biome.SpawnEntry(RabbitEntity.class, 4, 2, 3));
        }

        if (this.variant == ForestBiome.Variant.NORMAL) {
            this.passiveEntries.add(new Biome.SpawnEntry(WolfEntity.class, 5, 4, 4));
        }

        if (this.variant == ForestBiome.Variant.ROOFED) {
            this.decorator.treeAttempts = -999;
        }
    }

    @Override
    public AbstractTreeFeature pickTree(Random random) {
        if (this.variant == ForestBiome.Variant.ROOFED && random.nextInt(3) > 0) {
            return DARK_OAK_TREE;
        } else if (this.variant == ForestBiome.Variant.BIRCH || random.nextInt(5) == 0) {
            return BIRCH_TREE;
        } else {
            return random.nextInt(10) == 0 ? LARGE_TREE : TREE;
        }
    }

    @Override
    public BlockState getRandomFlower(Random random, BlockPos blockPos) {
        if (this.variant == ForestBiome.Variant.FLOWER) {
            double d = MathHelper.clamp((1.0 + FOLIAGE_NOISE.getValue(blockPos.getX() / 48.0, blockPos.getZ() / 48.0)) / 2.0, 0.0, 0.9999);
            return FLOWERS[(int)(d * FLOWERS.length)].defaultState();
        } else {
            return super.getRandomFlower(random, blockPos);
        }
    }

    @Override
    public void decorate(World world, Random random, BlockPos blockPos) {
        if (this.variant == ForestBiome.Variant.ROOFED) {
            this.placeTree(world, random, blockPos);
        }

        int i = random.nextInt(5) - 3;
        if (this.variant == ForestBiome.Variant.FLOWER) {
            i += 2;
        }

        this.placeDoublePlant(world, random, blockPos, i);
        super.decorate(world, random, blockPos);
    }

    protected void placeTree(World world, Random random, BlockPos blockPos) {
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                int k = i * 4 + 1 + 8 + random.nextInt(3);
                int l = j * 4 + 1 + 8 + random.nextInt(3);
                BlockPos blockPos2 = world.getHeight(blockPos.add(k, 0, l));
                if (random.nextInt(20) == 0) {
                    Feature feature = random.nextBoolean() ? new HugeRedMushroomFeature(false) : new HugeBrownMushroomFeature(false);
                    feature.place(world, random, blockPos2);
                } else {
                    AbstractTreeFeature abstractTreeFeature = this.pickTree(random);
                    abstractTreeFeature.prepare();
                    if (abstractTreeFeature.place(world, random, blockPos2)) {
                        abstractTreeFeature.placeSoil(world, random, blockPos2);
                    }
                }
            }
        }
    }

    protected void placeDoublePlant(World world, Random random, BlockPos blockPos, int i) {
        for (int j = 0; j < i; j++) {
            int k = random.nextInt(3);
            if (k == 0) {
                DOUBLE_PLANT.setVariant(Blocks.LILAC);
            } else if (k == 1) {
                DOUBLE_PLANT.setVariant(Blocks.ROSE_BUSH);
            } else if (k == 2) {
                DOUBLE_PLANT.setVariant(Blocks.PEONY);
            }

            for (int l = 0; l < 5; l++) {
                int m = random.nextInt(16) + 8;
                int n = random.nextInt(16) + 8;
                int o = random.nextInt(world.getHeight(blockPos.add(m, 0, n)).getY() + 32);
                if (DOUBLE_PLANT.place(world, random, new BlockPos(blockPos.getX() + m, o, blockPos.getZ() + n))) {
                    break;
                }
            }
        }
    }

    @Override
    public Class<? extends Biome> getType() {
        return ForestBiome.class;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getGrassColor(BlockPos blockPos) {
        int i = super.getGrassColor(blockPos);
        return this.variant == ForestBiome.Variant.ROOFED ? (i & 16711422) + 2634762 >> 1 : i;
    }

    public enum Variant {
        NORMAL,
        FLOWER,
        BIRCH,
        ROOFED;
    }
}

