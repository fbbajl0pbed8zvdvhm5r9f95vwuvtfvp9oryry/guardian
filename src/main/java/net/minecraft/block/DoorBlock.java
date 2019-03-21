package net.minecraft.block;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.DoorHinge;
import net.minecraft.block.state.property.Half;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemStack;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class DoorBlock extends Block {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    public static final BooleanProperty OPEN = net.minecraft.state.property.Properties.OPEN;
    public static final EnumProperty<DoorHinge> HINGE = net.minecraft.state.property.Properties.DOOR_HINGE;
    public static final BooleanProperty POWERED = net.minecraft.state.property.Properties.POWERED;
    public static final EnumProperty<Half> HALF = net.minecraft.state.property.Properties.HALF;
    protected static final VoxelShape SOUTH_SHAPE = Block.block(0.0, 0.0, 0.0, 16.0, 16.0, 3.0);
    protected static final VoxelShape NORTH_SHAPE = Block.block(0.0, 0.0, 13.0, 16.0, 16.0, 16.0);
    protected static final VoxelShape WEST_SHAPE = Block.block(13.0, 0.0, 0.0, 16.0, 16.0, 16.0);
    protected static final VoxelShape EAST_SHAPE = Block.block(0.0, 0.0, 0.0, 3.0, 16.0, 16.0);

    protected DoorBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(
            this.stateDefinition.any().set(FACING, Direction.NORTH).set(OPEN, false).set(HINGE, DoorHinge.LEFT).set(POWERED, false).set(HALF, Half.LOWER)
        );
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        Direction direction = blockState.get(FACING);
        boolean bl = !blockState.get(OPEN);
        boolean bl2 = blockState.get(HINGE) == DoorHinge.RIGHT;
        switch (direction) {
            case EAST:
            default:
                return bl ? EAST_SHAPE : (bl2 ? NORTH_SHAPE : SOUTH_SHAPE);
            case SOUTH:
                return bl ? SOUTH_SHAPE : (bl2 ? EAST_SHAPE : WEST_SHAPE);
            case WEST:
                return bl ? WEST_SHAPE : (bl2 ? SOUTH_SHAPE : NORTH_SHAPE);
            case NORTH:
                return bl ? NORTH_SHAPE : (bl2 ? WEST_SHAPE : EAST_SHAPE);
        }
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        Half half = blockState.get(HALF);
        if (direction.getAxis() != Direction.Axis.Y || half == Half.LOWER != (direction == Direction.UP)) {
            return half == Half.LOWER && direction == Direction.DOWN && !blockState.canSurvive(worldAccess, blockPos)
                ? Blocks.AIR.defaultState()
                : super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
        } else {
            return blockState2.getBlock() == this && blockState2.get(HALF) != half
                ? blockState.set(FACING, blockState2.get(FACING))
                    .set(OPEN, blockState2.get(OPEN))
                    .set(HINGE, blockState2.get(HINGE))
                    .set(POWERED, blockState2.get(POWERED))
                : Blocks.AIR.defaultState();
        }
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, @Nullable BlockEntity blockEntity, ItemStack itemStack
    ) {
        super.afterMinedByPlayer(world, playerEntity, blockPos, Blocks.AIR.defaultState(), blockEntity, itemStack);
    }

    @Override
    public void beforeMinedByPlayer(World world, BlockPos blockPos, BlockState blockState, PlayerEntity playerEntity) {
        Half half = blockState.get(HALF);
        BlockPos blockPos2 = half == Half.LOWER ? blockPos.up() : blockPos.down();
        BlockState blockState2 = world.getBlockState(blockPos2);
        if (blockState2.getBlock() == this && blockState2.get(HALF) != half) {
            world.setBlockState(blockPos2, Blocks.AIR.defaultState(), 35);
            world.doEvent(playerEntity, 2001, blockPos2, Block.serialize(blockState2));
            ItemStack itemStack = playerEntity.getItemInMainHand();
            if (!world.isClient && !playerEntity.isCreative()) {
                Block.dropItems(blockState, world, blockPos, null, playerEntity, itemStack);
                Block.dropItems(blockState2, world, blockPos2, null, playerEntity, itemStack);
            }
        }

        super.beforeMinedByPlayer(world, blockPos, blockState, playerEntity);
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        switch (entityNavigationType) {
            case LAND:
                return blockState.get(OPEN);
            case WATER:
                return false;
            case AIR:
                return blockState.get(OPEN);
            default:
                return false;
        }
    }

    private int getClosingSound() {
        return this.material == Material.IRON ? 1011 : 1012;
    }

    private int getOpeningSound() {
        return this.material == Material.IRON ? 1005 : 1006;
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockPos blockPos = blockPlaceContext.getPos();
        if (blockPos.getY() < 255 && blockPlaceContext.getWorld().getBlockState(blockPos.up()).canBeReplaced(blockPlaceContext)) {
            World world = blockPlaceContext.getWorld();
            boolean bl = world.hasNeighborSignal(blockPos) || world.hasNeighborSignal(blockPos.up());
            return this.defaultState()
                .set(FACING, blockPlaceContext.getFacing())
                .set(HINGE, this.getHinge(blockPlaceContext))
                .set(POWERED, bl)
                .set(OPEN, bl)
                .set(HALF, Half.LOWER);
        } else {
            return null;
        }
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        world.setBlockState(blockPos.up(), blockState.set(HALF, Half.UPPER), 3);
    }

    private DoorHinge getHinge(BlockPlaceContext blockPlaceContext) {
        BlockView blockView = blockPlaceContext.getWorld();
        BlockPos blockPos = blockPlaceContext.getPos();
        Direction direction = blockPlaceContext.getFacing();
        BlockPos blockPos2 = blockPos.up();
        Direction direction2 = direction.counterClockwiseY();
        BlockPos blockPos3 = blockPos.offset(direction2);
        BlockState blockState = blockView.getBlockState(blockPos3);
        BlockPos blockPos4 = blockPos2.offset(direction2);
        BlockState blockState2 = blockView.getBlockState(blockPos4);
        Direction direction3 = direction.clockwiseY();
        BlockPos blockPos5 = blockPos.offset(direction3);
        BlockState blockState3 = blockView.getBlockState(blockPos5);
        BlockPos blockPos6 = blockPos2.offset(direction3);
        BlockState blockState4 = blockView.getBlockState(blockPos6);
        int i = (isShapeFullBlock(blockState.getCollisionShape(blockView, blockPos3)) ? -1 : 0)
            + (isShapeFullBlock(blockState2.getCollisionShape(blockView, blockPos4)) ? -1 : 0)
            + (isShapeFullBlock(blockState3.getCollisionShape(blockView, blockPos5)) ? 1 : 0)
            + (isShapeFullBlock(blockState4.getCollisionShape(blockView, blockPos6)) ? 1 : 0);
        boolean bl = blockState.getBlock() == this && blockState.get(HALF) == Half.LOWER;
        boolean bl2 = blockState3.getBlock() == this && blockState3.get(HALF) == Half.LOWER;
        if ((!bl || bl2) && i <= 0) {
            if ((!bl2 || bl) && i >= 0) {
                int j = direction.getOffsetX();
                int k = direction.getOffsetZ();
                Vec3d vec3d = blockPlaceContext.m_97766456();
                double d = vec3d.x - blockPos.getX();
                double e = vec3d.z - blockPos.getZ();
                return (j >= 0 || !(e < 0.5)) && (j <= 0 || !(e > 0.5)) && (k >= 0 || !(d > 0.5)) && (k <= 0 || !(d < 0.5)) ? DoorHinge.LEFT : DoorHinge.RIGHT;
            } else {
                return DoorHinge.LEFT;
            }
        } else {
            return DoorHinge.RIGHT;
        }
    }

    @Override
    public boolean use(
        BlockState blockState, World world, BlockPos blockPos, PlayerEntity playerEntity, InteractionHand interactionHand, BlockHitResult blockHitResult
    ) {
        if (this.material == Material.IRON) {
            return false;
        }

        blockState = blockState.m_70434050(OPEN);
        world.setBlockState(blockPos, blockState, 10);
        world.doEvent(playerEntity, blockState.get(OPEN) ? this.getOpeningSound() : this.getClosingSound(), blockPos, 0);
        return true;
    }

    public void updateOpenState(World world, BlockPos blockPos, boolean bl) {
        BlockState blockState = world.getBlockState(blockPos);
        if (blockState.getBlock() == this && blockState.get(OPEN) != bl) {
            world.setBlockState(blockPos, blockState.set(OPEN, bl), 10);
            this.playSound(world, blockPos, bl);
        }
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        boolean bl = world.hasNeighborSignal(blockPos)
            || world.hasNeighborSignal(blockPos.offset(blockState.get(HALF) == Half.LOWER ? Direction.UP : Direction.DOWN));
        if (block != this && bl != blockState.get(POWERED)) {
            if (bl != blockState.get(OPEN)) {
                this.playSound(world, blockPos, bl);
            }

            world.setBlockState(blockPos, blockState.set(POWERED, bl).set(OPEN, bl), 2);
        }
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.down();
        BlockState blockState2 = worldView.getBlockState(blockPos2);
        return blockState.get(HALF) == Half.LOWER
            ? Block.isFaceFull(blockState2.getCollisionShape(worldView, blockPos2), Direction.UP)
            : blockState2.getBlock() == this;
    }

    private void playSound(World world, BlockPos blockPos, boolean bl) {
        world.doEvent(null, bl ? this.getOpeningSound() : this.getClosingSound(), blockPos, 0);
    }

    @Override
    public PistonMoveBehavior getPistonMoveBehavior(BlockState blockState) {
        return PistonMoveBehavior.DESTROY;
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockMirror == BlockMirror.NONE ? blockState : blockState.rotate(blockMirror.rotation(blockState.get(FACING))).m_70434050(HINGE);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public long getSeed(BlockState blockState, BlockPos blockPos) {
        return MathHelper.hashCode(blockPos.getX(), blockPos.down(blockState.get(HALF) == Half.LOWER ? 0 : 1).getY(), blockPos.getZ());
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HALF, FACING, OPEN, HINGE, POWERED);
    }
}

