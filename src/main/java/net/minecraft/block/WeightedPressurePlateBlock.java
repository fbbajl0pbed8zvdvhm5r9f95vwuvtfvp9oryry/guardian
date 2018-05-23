package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.IntegerProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class WeightedPressurePlateBlock extends AbstractPressurePlateBlock {
    public static final IntegerProperty POWER = net.minecraft.state.property.Properties.POWER;
    private final int weight;

    protected WeightedPressurePlateBlock(int i, Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(POWER, 0));
        this.weight = i;
    }

    @Override
    protected int calculateOutputSignal(World world, BlockPos blockPos) {
        int i = Math.min(world.getEntitiesOfType(Entity.class, COLLISION_SHAPE.move(blockPos)).size(), this.weight);
        if (i > 0) {
            float f = (float)Math.min(this.weight, i) / this.weight;
            return MathHelper.ceil(f * 15.0F);
        } else {
            return 0;
        }
    }

    @Override
    protected void playPressSound(WorldAccess worldAccess, BlockPos blockPos) {
        worldAccess.playSound(null, blockPos, SoundEvents.BLOCK_METAL_PRESSUREPLATE_CLICK_ON, SoundCategory.BLOCKS, 0.3F, 0.90000004F);
    }

    @Override
    protected void playUnpressSound(WorldAccess worldAccess, BlockPos blockPos) {
        worldAccess.playSound(null, blockPos, SoundEvents.BLOCK_METAL_PRESSUREPLATE_CLICK_OFF, SoundCategory.BLOCKS, 0.3F, 0.75F);
    }

    @Override
    protected int getOutputSignal(BlockState blockState) {
        return blockState.get(POWER);
    }

    @Override
    protected BlockState setOutputSignal(BlockState blockState, int i) {
        return blockState.set(POWER, i);
    }

    @Override
    public int getTickRate(WorldView worldView) {
        return 10;
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWER);
    }
}

