package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.ItemLike;
import net.minecraft.item.Items;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

public class PotatoesBlock extends WheatBlock {
    private static final VoxelShape[] SHAPES = new VoxelShape[]{
        Block.block(0.0, 0.0, 0.0, 16.0, 2.0, 16.0),
        Block.block(0.0, 0.0, 0.0, 16.0, 3.0, 16.0),
        Block.block(0.0, 0.0, 0.0, 16.0, 4.0, 16.0),
        Block.block(0.0, 0.0, 0.0, 16.0, 5.0, 16.0),
        Block.block(0.0, 0.0, 0.0, 16.0, 6.0, 16.0),
        Block.block(0.0, 0.0, 0.0, 16.0, 7.0, 16.0),
        Block.block(0.0, 0.0, 0.0, 16.0, 8.0, 16.0),
        Block.block(0.0, 0.0, 0.0, 16.0, 9.0, 16.0)
    };

    public PotatoesBlock(Block.Properties properties) {
        super(properties);
    }

    @Environment(EnvType.CLIENT)
    @Override
    protected ItemLike getSeedItem() {
        return Items.POTATO;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        return SHAPES[blockState.get(this.getAgeProperty())];
    }
}

