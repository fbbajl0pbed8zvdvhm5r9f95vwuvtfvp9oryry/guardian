package net.minecraft.block;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.DaylightDetectorBlockEntity;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.IntegerProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

public class DaylightDetectorBlock extends BlockWithBlockEntity {
    public static final IntegerProperty POWER = net.minecraft.state.property.Properties.POWER;
    public static final BooleanProperty INVERTED = net.minecraft.state.property.Properties.INVERTED;
    protected static final VoxelShape SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.375, 1.0);

    public DaylightDetectorBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(POWER, 0).set(INVERTED, false));
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public int getSignal(BlockState blockState, BlockView blockView, BlockPos blockPos, Direction direction) {
        return blockState.get(POWER);
    }

    public static void updateOutputState(BlockState blockState, World world, BlockPos blockPos) {
        if (world.dimension.hasSkyLight()) {
            int i = world.getLight(LightType.SKY, blockPos) - world.getAmbientDarkness();
            float f = world.getSunAngle(1.0F);
            boolean bl = blockState.get(INVERTED);
            if (bl) {
                i = 15 - i;
            } else if (i > 0) {
                float g = f < (float) Math.PI ? 0.0F : (float) (Math.PI * 2);
                f += (g - f) * 0.2F;
                i = Math.round(i * MathHelper.cos(f));
            }

            i = MathHelper.clamp(i, 0, 15);
            if (blockState.get(POWER) != i) {
                world.setBlockState(blockPos, blockState.set(POWER, i), 3);
            }
        }
    }

    @Override
    public boolean use(
        BlockState blockState,
        World world,
        BlockPos blockPos,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        if (playerEntity.canModifyWorld()) {
            if (world.isClient) {
                return true;
            }

            BlockState blockState2 = blockState.next(INVERTED);
            world.setBlockState(blockPos, blockState2, 4);
            updateOutputState(blockState2, world, blockPos);
            return true;
        } else {
            return super.use(blockState, world, blockPos, playerEntity, interactionHand, direction, f, g, h);
        }
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.MODEL;
    }

    @Override
    public boolean isSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public BlockEntity createBlockEntity(BlockView blockView) {
        return new DaylightDetectorBlockEntity();
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWER, INVERTED);
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return direction == Direction.DOWN ? FaceShape.SOLID : FaceShape.UNDEFINED;
    }
}

