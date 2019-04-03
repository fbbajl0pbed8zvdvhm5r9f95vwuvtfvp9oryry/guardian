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

public class C_5558078 extends Feature<ProbabilityFeatureConfiguration> {
    private static final BlockState f_5084472 = Blocks.BAMBOO
        .defaultState()
        .set(BambooBlock.AGE, 1)
        .set(BambooBlock.LEAVES, BambooLeaves.f_0126596)
        .set(BambooBlock.STAGE, 0);
    private static final BlockState f_3036207 = f_5084472.set(BambooBlock.LEAVES, BambooLeaves.f_6119958).set(BambooBlock.STAGE, 1);
    private static final BlockState f_1505205 = f_5084472.set(BambooBlock.LEAVES, BambooLeaves.f_6119958);
    private static final BlockState f_7621622 = f_5084472.set(BambooBlock.LEAVES, BambooLeaves.f_3503324);

    public C_5558078(Function<Dynamic<?>, ? extends ProbabilityFeatureConfiguration> function) {
        super(function);
    }

    public boolean place(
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
                                if (worldAccess.getBlockState(mutable2).getBlock().is(BlockTags.f_3163538)) {
                                    worldAccess.setBlockState(mutable2, Blocks.PODZOL.defaultState(), 2);
                                }
                            }
                        }
                    }
                }

                for (int p = 0; p < j && worldAccess.isAir(mutable); p++) {
                    worldAccess.setBlockState(mutable, f_5084472, 2);
                    mutable.move(Direction.UP, 1);
                }

                if (mutable.getY() - blockPos.getY() >= 3) {
                    worldAccess.setBlockState(mutable, f_3036207, 2);
                    worldAccess.setBlockState(mutable.move(Direction.DOWN, 1), f_1505205, 2);
                    worldAccess.setBlockState(mutable.move(Direction.DOWN, 1), f_7621622, 2);
                }
            }

            i++;
        }

        return i > 0;
    }
}

