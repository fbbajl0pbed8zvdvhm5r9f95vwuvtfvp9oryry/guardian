package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.IntegerProperty;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class NetherWartBlock extends PlantBlock {
    public static final IntegerProperty AGE = net.minecraft.state.property.Properties.AGE_3;
    private static final VoxelShape[] SHAPES = new VoxelShape[]{
        Block.block(0.0, 0.0, 0.0, 16.0, 5.0, 16.0),
        Block.block(0.0, 0.0, 0.0, 16.0, 8.0, 16.0),
        Block.block(0.0, 0.0, 0.0, 16.0, 11.0, 16.0),
        Block.block(0.0, 0.0, 0.0, 16.0, 14.0, 16.0)
    };

    protected NetherWartBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(AGE, 0));
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        return SHAPES[blockState.get(AGE)];
    }

    @Override
    protected boolean canBePlacedOn(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return blockState.getBlock() == Blocks.SOUL_SAND;
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        int i = blockState.get(AGE);
        if (i < 3 && random.nextInt(10) == 0) {
            blockState = blockState.set(AGE, i + 1);
            world.setBlockState(blockPos, blockState, 2);
        }

        super.tick(blockState, world, blockPos, random);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack getPickItem(BlockView blockView, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(Items.NETHER_WART);
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }
}

