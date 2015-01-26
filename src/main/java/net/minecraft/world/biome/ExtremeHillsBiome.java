package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.InfestedBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.BlockStateStorage;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.SpruceTreeFeature;
import net.minecraft.world.gen.feature.VeinFeature;

public class ExtremeHillsBiome extends Biome {
    private Feature monsterEggVein = new VeinFeature(Blocks.MONSTER_EGG.defaultState().set(InfestedBlock.VARIANT, InfestedBlock.Variant.STONE), 9);
    private SpruceTreeFeature spruceTree = new SpruceTreeFeature(false);
    private int normalVariant = 0;
    private int moreTreesVariant = 1;
    private int mutatedVariant = 2;
    private int variant = this.normalVariant;

    protected ExtremeHillsBiome(int i, boolean bl) {
        super(i);
        if (bl) {
            this.decorator.treeAttempts = 3;
            this.variant = this.moreTreesVariant;
        }
    }

    @Override
    public AbstractTreeFeature pickTree(Random random) {
        return random.nextInt(3) > 0 ? this.spruceTree : super.pickTree(random);
    }

    @Override
    public void decorate(World world, Random random, BlockPos blockPos) {
        super.decorate(world, random, blockPos);
        int i = 3 + random.nextInt(6);

        for (int j = 0; j < i; j++) {
            int k = random.nextInt(16);
            int l = random.nextInt(28) + 4;
            int m = random.nextInt(16);
            BlockPos blockPos2 = blockPos.add(k, l, m);
            if (world.getBlockState(blockPos2).getBlock() == Blocks.STONE) {
                world.setBlockState(blockPos2, Blocks.EMERALD_ORE.defaultState(), 2);
            }
        }

        for (int n = 0; n < 7; n++) {
            int o = random.nextInt(16);
            int p = random.nextInt(64);
            int q = random.nextInt(16);
            this.monsterEggVein.place(world, random, blockPos.add(o, p, q));
        }
    }

    @Override
    public void prepareAndBuildSurfaces(World world, Random random, BlockStateStorage blockStateStorage, int i, int j, double d) {
        this.surfaceBlock = Blocks.GRASS.defaultState();
        this.subsurfaceBlock = Blocks.DIRT.defaultState();
        if ((d < -1.0 || d > 2.0) && this.variant == this.mutatedVariant) {
            this.surfaceBlock = Blocks.GRAVEL.defaultState();
            this.subsurfaceBlock = Blocks.GRAVEL.defaultState();
        } else if (d > 1.0 && this.variant != this.moreTreesVariant) {
            this.surfaceBlock = Blocks.STONE.defaultState();
            this.subsurfaceBlock = Blocks.STONE.defaultState();
        }

        this.buildSurfaces(world, random, blockStateStorage, i, j, d);
    }

    private ExtremeHillsBiome mutate(Biome biome) {
        this.variant = this.mutatedVariant;
        this.setColor(biome.biomeColor, true);
        this.setName(biome.name + " M");
        this.setHeight(new Biome.Height(biome.baseHeight, biome.heightVariation));
        this.setTemperatureAndDownfall(biome.temperature, biome.downfall);
        return this;
    }

    @Override
    protected Biome mutate(int i) {
        return new ExtremeHillsBiome(i, false).mutate(this);
    }
}

