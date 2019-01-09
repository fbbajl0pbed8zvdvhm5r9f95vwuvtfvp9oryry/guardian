package net.minecraft.block;

import javax.annotation.Nullable;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.menu.AnvilMenu;
import net.minecraft.inventory.menu.EmptyMenuProvider;
import net.minecraft.inventory.menu.NamedMenuProvider;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_69568211;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class AnvilBlock extends FallingBlock {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    private static final VoxelShape BASE_SHAPE = Block.block(2.0, 0.0, 2.0, 14.0, 4.0, 14.0);
    private static final VoxelShape LEG_1_SHAPE_X = Block.block(3.0, 4.0, 4.0, 13.0, 5.0, 12.0);
    private static final VoxelShape LEG_2_SHAPE_X = Block.block(4.0, 5.0, 6.0, 12.0, 10.0, 10.0);
    private static final VoxelShape TOP_SHAPE_X = Block.block(0.0, 10.0, 3.0, 16.0, 16.0, 13.0);
    private static final VoxelShape LEG_1_SHAPE_Z = Block.block(4.0, 4.0, 3.0, 12.0, 5.0, 13.0);
    private static final VoxelShape LEG_2_SHAPE_Z = Block.block(6.0, 5.0, 4.0, 10.0, 10.0, 12.0);
    private static final VoxelShape TOP_SHAPE_Z = Block.block(3.0, 10.0, 0.0, 13.0, 16.0, 16.0);
    private static final VoxelShape SHAPE_Z = VoxelShapes.or(BASE_SHAPE, VoxelShapes.or(LEG_1_SHAPE_X, VoxelShapes.or(LEG_2_SHAPE_X, TOP_SHAPE_X)));
    private static final VoxelShape SHAPE_X = VoxelShapes.or(BASE_SHAPE, VoxelShapes.or(LEG_1_SHAPE_Z, VoxelShapes.or(LEG_2_SHAPE_Z, TOP_SHAPE_Z)));
    private static final TranslatableText f_77364858 = new TranslatableText("container.repair");

    public AnvilBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH));
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.defaultState().set(FACING, blockPlaceContext.getFacing().clockwiseY());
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
        playerEntity.m_82890790(blockState.m_35083504(world, blockPos));
        return true;
    }

    @Nullable
    @Override
    public NamedMenuProvider m_68246705(BlockState blockState, World world, BlockPos blockPos) {
        return new EmptyMenuProvider(
            (i, playerInventory, playerEntity) -> new AnvilMenu(i, playerInventory, C_69568211.m_63963117(world, blockPos)), f_77364858
        );
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        Direction direction = blockState.get(FACING);
        return direction.getAxis() == Direction.Axis.X ? SHAPE_Z : SHAPE_X;
    }

    @Override
    protected void beforeStartFalling(FallingBlockEntity fallingBlockEntity) {
        fallingBlockEntity.setHurtingEntities(true);
    }

    @Override
    public void land(World world, BlockPos blockPos, BlockState blockState, BlockState blockState2) {
        world.doEvent(1031, blockPos, 0);
    }

    @Override
    public void pop(World world, BlockPos blockPos) {
        world.doEvent(1029, blockPos, 0);
    }

    @Nullable
    public static BlockState damage(BlockState blockState) {
        Block block = blockState.getBlock();
        if (block == Blocks.ANVIL) {
            return Blocks.CHIPPED_ANVIL.defaultState().set(FACING, blockState.get(FACING));
        } else {
            return block == Blocks.CHIPPED_ANVIL ? Blocks.DAMAGED_ANVIL.defaultState().set(FACING, blockState.get(FACING)) : null;
        }
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        return false;
    }
}

