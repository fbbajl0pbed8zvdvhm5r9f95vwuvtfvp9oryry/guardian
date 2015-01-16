package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.LogBlock;
import net.minecraft.block.PlanksBlock__Variant;
import net.minecraft.block.TallPlantBlock__Type;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.passive.animal.ChickenEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.BushFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.GiantJungleTreeFeature;
import net.minecraft.world.gen.feature.MelonPatchFeature;
import net.minecraft.world.gen.feature.TallPlantFeature;
import net.minecraft.world.gen.feature.TreeFeature;
import net.minecraft.world.gen.feature.VineFeature;

public class JungleBiome extends Biome {
    private boolean edge;
    private static final BlockState LOG = Blocks.LOG.defaultState().set(LogBlock.VARIANT, PlanksBlock__Variant.JUNGLE);
    private static final BlockState JUNGLE_LEAVES = Blocks.LEAVES.defaultState().set(LeavesBlock.VARIANT, PlanksBlock__Variant.JUNGLE);
    private static final BlockState OAK_LEAVES = Blocks.LEAVES.defaultState().set(LeavesBlock.VARIANT, PlanksBlock__Variant.OAK);

    public JungleBiome(int var1, boolean var2) {
        super(var1);
        this.edge = var2;
        if (var2) {
            this.decorator.treeAttempts = 2;
        } else {
            this.decorator.treeAttempts = 50;
        }

        this.decorator.grassAttempts = 25;
        this.decorator.flowerAttempts = 4;
        if (!var2) {
            this.monsterEntries.add(new Biome__SpawnEntry(OcelotEntity.class, 2, 1, 1));
        }

        this.passiveEntries.add(new Biome__SpawnEntry(ChickenEntity.class, 10, 4, 4));
    }

    @Override
    public AbstractTreeFeature pickTree(Random var1) {
        if (var1.nextInt(10) == 0) {
            return this.largeTree;
        } else if (var1.nextInt(2) == 0) {
            return new BushFeature(LOG, OAK_LEAVES);
        } else {
            return !this.edge && var1.nextInt(3) == 0
                ? new GiantJungleTreeFeature(false, 10, 20, LOG, JUNGLE_LEAVES)
                : new TreeFeature(false, 4 + var1.nextInt(7), LOG, JUNGLE_LEAVES, true);
        }
    }

    @Override
    public Feature pickPlant(Random var1) {
        return var1.nextInt(4) == 0 ? new TallPlantFeature(TallPlantBlock__Type.FERN) : new TallPlantFeature(TallPlantBlock__Type.GRASS);
    }

    @Override
    public void decorate(World var1, Random var2, BlockPos var3) {
        super.decorate(var1, var2, var3);
        int var4 = var2.nextInt(16) + 8;
        int var5 = var2.nextInt(16) + 8;
        int var6 = var2.nextInt(var1.getHeight(var3.add(var4, 0, var5)).getY() * 2);
        new MelonPatchFeature().place(var1, var2, var3.add(var4, var6, var5));
        VineFeature var9 = new VineFeature();

        for (int var10 = 0; var10 < 50; var10++) {
            var6 = var2.nextInt(16) + 8;
            short var7 = 128;
            int var8 = var2.nextInt(16) + 8;
            var9.place(var1, var2, var3.add(var6, 128, var8));
        }
    }
}

