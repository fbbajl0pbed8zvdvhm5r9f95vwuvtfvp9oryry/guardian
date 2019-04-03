package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.BambooBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.BambooLeaves;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.ProbabilityFeatureConfiguration;

public class C_02496452 extends Feature<ProbabilityFeatureConfiguration> {
    private static final BlockState f_76010543 = Blocks.BAMBOO
        .defaultState()
        .set(BambooBlock.AGE, 1)
        .set(BambooBlock.LEAVES, BambooLeaves.NONE)
        .set(BambooBlock.STAGE, 0);
    private static final BlockState f_99270970 = f_76010543.set(BambooBlock.LEAVES, BambooLeaves.LARGE).set(BambooBlock.STAGE, 1);
    private static final BlockState f_42563648 = f_76010543.set(BambooBlock.LEAVES, BambooLeaves.LARGE);
    private static final BlockState f_22149778 = f_76010543.set(BambooBlock.LEAVES, BambooLeaves.SMALL);

    public C_02496452(Function<Dynamic<?>, ? extends ProbabilityFeatureConfiguration> function) {
        super(function);
    }

    public boolean m_80832680(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        ProbabilityFeatureConfiguration probabilityFeatureConfiguration
    ) {
        int i = 0;
        BlockPos.Mutable mutable = new BlockPos.Mutable(blockPos);
        BlockPos.Mutable mutable2 = new BlockPos.Mutable(blockPos);
        if (worldAccess.isAir(mutable)) {
            if (Blocks.BAMBOO.defaultState().canSurvive(worldAccess, mutable)) {
                int j = random.nextInt(12) + 5;
                if (random.nextFloat() < probabilityFeatureConfiguration.probability) {
                    int k = random.nextInt(4) + 1;

                    for (int l = blockPos.getX() - k; l <= blockPos.getX() + k; l++) {
                        for (int m = blockPos.getZ() - k; m <= blockPos.getZ() + k; m++) {
                            int n = l - blockPos.getX();
                            int o = m - blockPos.getZ();
                            if (n * n + o * o <= k * k) {
                                mutable2.set(l, worldAccess.getHeight(HeightMap.Type.WORLD_SURFACE, l, m) - 1, m);
                                if (worldAccess.getBlockState(mutable2).getBlock().is(BlockTags.DIRT_LIKE)) {
                                    worldAccess.setBlockState(mutable2, Blocks.PODZOL.defaultState(), 2);
                                }
                            }
                        }
                    }
                }

                for (int p = 0; p < j && worldAccess.isAir(mutable); p++) {
                    worldAccess.setBlockState(mutable, f_76010543, 2);
                    mutable.move(Direction.UP, 1);
                }

                if (mutable.getY() - blockPos.getY() >= 3) {
                    worldAccess.setBlockState(mutable, f_99270970, 2);
                    worldAccess.setBlockState(mutable.move(Direction.DOWN, 1), f_42563648, 2);
                    worldAccess.setBlockState(mutable.move(Direction.DOWN, 1), f_22149778, 2);
                }
            }

            i++;
        }

        return i > 0;
    }
}

