package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;

public class GroundBushFeature extends AbstractTreeFeature<FlowerConfiguration> {
    private final BlockState leaves;
    private final BlockState log;

    public GroundBushFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function, BlockState blockState, BlockState blockState2) {
        super(function, false);
        this.log = blockState;
        this.leaves = blockState2;
    }

    @Override
    public boolean doPlace(Set<BlockPos> set, WorldAccess worldAccess, Random random, BlockPos blockPos) {
        for (BlockState blockState = worldAccess.getBlockState(blockPos);
            (blockState.isAir() || blockState.is(BlockTags.LEAVES)) && blockPos.getY() > 0;
            blockState = worldAccess.getBlockState(blockPos)
        ) {
            blockPos = blockPos.down();
        }

        Block block = worldAccess.getBlockState(blockPos).getBlock();
        if (Block.isDirt(block) || block == Blocks.GRASS_BLOCK) {
            blockPos = blockPos.up();
            this.setBlockState(set, worldAccess, blockPos, this.log);

            for (int i = blockPos.getY(); i <= blockPos.getY() + 2; i++) {
                int j = i - blockPos.getY();
                int k = 2 - j;

                for (int l = blockPos.getX() - k; l <= blockPos.getX() + k; l++) {
                    int m = l - blockPos.getX();

                    for (int n = blockPos.getZ() - k; n <= blockPos.getZ() + k; n++) {
                        int o = n - blockPos.getZ();
                        if (Math.abs(m) != k || Math.abs(o) != k || random.nextInt(2) != 0) {
                            BlockPos blockPos2 = new BlockPos(l, i, n);
                            BlockState blockState2 = worldAccess.getBlockState(blockPos2);
                            if (blockState2.isAir() || blockState2.is(BlockTags.LEAVES)) {
                                this.setBlockState(worldAccess, blockPos2, this.leaves);
                            }
                        }
                    }
                }
            }
        }

        return true;
    }
}

