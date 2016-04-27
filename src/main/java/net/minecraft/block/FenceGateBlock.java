package net.minecraft.block;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class FenceGateBlock extends HorizontalFacingBlock {
    public static final BooleanProperty OPEN = BooleanProperty.of("open");
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    public static final BooleanProperty IN_WALL = BooleanProperty.of("in_wall");
    protected static final Box SHAPE_Z = new Box(0.0, 0.0, 0.375, 1.0, 1.0, 0.625);
    protected static final Box SHAPE_X = new Box(0.375, 0.0, 0.0, 0.625, 1.0, 1.0);
    protected static final Box IN_WALL_SHAPE_Z = new Box(0.0, 0.0, 0.375, 1.0, 0.8125, 0.625);
    protected static final Box IN_WALL_SHAPE_X = new Box(0.375, 0.0, 0.0, 0.625, 0.8125, 1.0);
    protected static final Box COLLISION_SHAPE_Z = new Box(0.0, 0.0, 0.375, 1.0, 1.5, 0.625);
    protected static final Box COLLISION_SHAPE_X = new Box(0.375, 0.0, 0.0, 0.625, 1.5, 1.0);

    public FenceGateBlock(PlanksBlock.Variant variant) {
        super(Material.WOOD, variant.getColor());
        this.setDefaultState(this.stateDefinition.any().set(OPEN, false).set(POWERED, false).set(IN_WALL, false));
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        blockState = this.resolveVirtualProperties(blockState, worldView, blockPos);
        if (blockState.get(IN_WALL)) {
            return blockState.get(FACING).getAxis() == Direction.Axis.X ? IN_WALL_SHAPE_X : IN_WALL_SHAPE_Z;
        } else {
            return blockState.get(FACING).getAxis() == Direction.Axis.X ? SHAPE_X : SHAPE_Z;
        }
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        Direction.Axis axis = blockState.get(FACING).getAxis();
        if (axis == Direction.Axis.Z
                && (
                    worldView.getBlockState(blockPos.west()).getBlock() == Blocks.COBBLESTONE_WALL
                        || worldView.getBlockState(blockPos.east()).getBlock() == Blocks.COBBLESTONE_WALL
                )
            || axis == Direction.Axis.X
                && (
                    worldView.getBlockState(blockPos.north()).getBlock() == Blocks.COBBLESTONE_WALL
                        || worldView.getBlockState(blockPos.south()).getBlock() == Blocks.COBBLESTONE_WALL
                )) {
            blockState = blockState.set(IN_WALL, true);
        }

        return blockState;
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState.rotate(blockMirror.rotation(blockState.get(FACING)));
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        return world.getBlockState(blockPos.down()).getMaterial().isSolid() ? super.canBePlaced(world, blockPos) : false;
    }

    @Nullable
    @Override
    public Box getCollisionShape(BlockState blockState, World world, BlockPos blockPos) {
        if (blockState.get(OPEN)) {
            return EMPTY_BLOCK_SHAPE;
        } else {
            return blockState.get(FACING).getAxis() == Direction.Axis.Z ? COLLISION_SHAPE_Z : COLLISION_SHAPE_X;
        }
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean canWalkThrough(WorldView worldView, BlockPos blockPos) {
        return worldView.getBlockState(blockPos).get(OPEN);
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        return this.defaultState().set(FACING, livingEntity.getHorizontalFacing()).set(OPEN, false).set(POWERED, false).set(IN_WALL, false);
    }

    @Override
    public boolean use(
        World world,
        BlockPos blockPos,
        BlockState blockState,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        @Nullable ItemStack itemStack,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        if (blockState.get(OPEN)) {
            blockState = blockState.set(OPEN, false);
            world.setBlockState(blockPos, blockState, 10);
        } else {
            Direction direction2 = Direction.byRotation(playerEntity.yaw);
            if (blockState.get(FACING) == direction2.getOpposite()) {
                blockState = blockState.set(FACING, direction2);
            }

            blockState = blockState.set(OPEN, true);
            world.setBlockState(blockPos, blockState, 10);
        }

        world.doEvent(playerEntity, blockState.get(OPEN) ? 1008 : 1014, blockPos, 0);
        return true;
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block) {
        if (!world.isClient) {
            boolean bl = world.hasNeighborSignal(blockPos);
            if (bl || block.defaultState().isSignalSource()) {
                if (bl && !blockState.get(OPEN) && !blockState.get(POWERED)) {
                    world.setBlockState(blockPos, blockState.set(OPEN, true).set(POWERED, true), 2);
                    world.doEvent(null, 1008, blockPos, 0);
                } else if (!bl && blockState.get(OPEN) && blockState.get(POWERED)) {
                    world.setBlockState(blockPos, blockState.set(OPEN, false).set(POWERED, false), 2);
                    world.doEvent(null, 1014, blockPos, 0);
                } else if (bl != blockState.get(POWERED)) {
                    world.setBlockState(blockPos, blockState.set(POWERED, bl), 2);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return true;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(FACING, Direction.byIdHorizontal(i)).set(OPEN, (i & 4) != 0).set(POWERED, (i & 8) != 0);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        i |= blockState.get(FACING).getIdHorizontal();
        if (blockState.get(POWERED)) {
            i |= 8;
        }

        if (blockState.get(OPEN)) {
            i |= 4;
        }

        return i;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, OPEN, POWERED, IN_WALL);
    }
}

