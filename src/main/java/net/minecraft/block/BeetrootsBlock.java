package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.ItemLike;
import net.minecraft.item.Items;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.IntegerProperty;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class BeetrootsBlock extends WheatBlock {
    public static final IntegerProperty AGE = net.minecraft.state.property.Properties.AGE_3;
    private static final VoxelShape[] SHAPES = new VoxelShape[]{
        Block.block(0.0, 0.0, 0.0, 16.0, 2.0, 16.0),
        Block.block(0.0, 0.0, 0.0, 16.0, 4.0, 16.0),
        Block.block(0.0, 0.0, 0.0, 16.0, 6.0, 16.0),
        Block.block(0.0, 0.0, 0.0, 16.0, 8.0, 16.0)
    };

    public BeetrootsBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public IntegerProperty getAgeProperty() {
        return AGE;
    }

    @Override
    public int getMaxAge() {
        return 3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    protected ItemLike getSeedItem() {
        return Items.BEETROOT_SEEDS;
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (random.nextInt(3) != 0) {
            super.tick(blockState, world, blockPos, random);
        }
    }

    @Override
    protected int getRandomAgeIncrease(World world) {
        return super.getRandomAgeIncrease(world) / 3;
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        return SHAPES[blockState.get(this.getAgeProperty())];
    }
}

