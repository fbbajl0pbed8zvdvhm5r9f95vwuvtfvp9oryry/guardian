package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.ItemLike;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class GravelBlock extends FallingBlock {
    public GravelBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        if (i > 3) {
            i = 3;
        }

        return world.random.nextInt(10 - i * 3) == 0 ? Items.FLINT : super.getDropItem(blockState, world, blockPos, i);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getParticleColor(BlockState blockState) {
        return -8356741;
    }
}

