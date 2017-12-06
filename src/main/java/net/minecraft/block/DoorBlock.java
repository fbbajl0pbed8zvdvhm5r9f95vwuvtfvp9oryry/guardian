package net.minecraft.block;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DoorBlock extends Block {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    public static final BooleanProperty OPEN = BooleanProperty.of("open");
    public static final EnumProperty<DoorBlock.Hinge> HINGE = EnumProperty.of("hinge", DoorBlock.Hinge.class);
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    public static final EnumProperty<DoorBlock.Half> HALF = EnumProperty.of("half", DoorBlock.Half.class);
    protected static final VoxelShape SOUTH_SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 1.0, 0.1875);
    protected static final VoxelShape NORTH_SHAPE = VoxelShapes.block(0.0, 0.0, 0.8125, 1.0, 1.0, 1.0);
    protected static final VoxelShape WEST_SHAPE = VoxelShapes.block(0.8125, 0.0, 0.0, 1.0, 1.0, 1.0);
    protected static final VoxelShape EAST_SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 0.1875, 1.0, 1.0);

    protected DoorBlock(Material material, MapColor mapColor) {
        super(material, mapColor);
        this.setDefaultState(
            this.stateDefinition
                .any()
                .set(FACING, Direction.NORTH)
                .set(OPEN, false)
                .set(HINGE, DoorBlock.Hinge.LEFT)
                .set(POWERED, false)
                .set(HALF, DoorBlock.Half.LOWER)
        );
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        Direction direction = blockState.get(FACING);
        boolean bl = !blockState.get(OPEN);
        boolean bl2 = blockState.get(HINGE) == DoorBlock.Hinge.RIGHT;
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
    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, World world, BlockPos blockPos, BlockPos blockPos2) {
        DoorBlock.Half half = blockState.get(HALF);
        if (direction.getAxis() != Direction.Axis.Y || half == DoorBlock.Half.LOWER != (direction == Direction.UP)) {
            return half == DoorBlock.Half.LOWER && direction == Direction.DOWN && !blockState.getOutlineShape(world, blockPos)
                ? Blocks.AIR.defaultState()
                : super.updateShape(blockState, direction, blockState2, world, blockPos, blockPos2);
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
        DoorBlock.Half half = blockState.get(HALF);
        boolean bl = half == DoorBlock.Half.LOWER;
        BlockPos blockPos2 = bl ? blockPos.up() : blockPos.down();
        BlockState blockState2 = world.getBlockState(blockPos2);
        if (blockState2.getBlock() == this && blockState2.get(HALF) != half) {
            world.setBlockState(blockPos2, Blocks.AIR.defaultState(), 19);
            world.doEvent(playerEntity, 2001, blockPos2, Block.serialize(blockState2));
            if (!world.isClient && !playerEntity.isCreative()) {
                if (bl) {
                    blockState.dropItems(world, blockPos, 0);
                } else {
                    blockState2.dropItems(world, blockPos2, 0);
                }
            }
        }

        super.beforeMinedByPlayer(world, blockPos, blockState, playerEntity);
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return blockState.get(OPEN);
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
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
                .set(HALF, DoorBlock.Half.LOWER);
        } else {
            return null;
        }
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        world.setBlockState(blockPos.up(), blockState.set(HALF, DoorBlock.Half.UPPER), 3);
    }

    private DoorBlock.Hinge getHinge(BlockPlaceContext blockPlaceContext) {
        World world = blockPlaceContext.getWorld();
        BlockPos blockPos = blockPlaceContext.getPos();
        Direction direction = blockPlaceContext.getFacing();
        BlockPos blockPos2 = blockPos.up();
        Direction direction2 = direction.counterClockwiseY();
        BlockState blockState = world.getBlockState(blockPos.offset(direction2));
        BlockState blockState2 = world.getBlockState(blockPos2.offset(direction2));
        Direction direction3 = direction.clockwiseY();
        BlockState blockState3 = world.getBlockState(blockPos.offset(direction3));
        BlockState blockState4 = world.getBlockState(blockPos2.offset(direction3));
        int i = (blockState.blocksAmbientLight() ? -1 : 0)
            + (blockState2.blocksAmbientLight() ? -1 : 0)
            + (blockState3.blocksAmbientLight() ? 1 : 0)
            + (blockState4.blocksAmbientLight() ? 1 : 0);
        boolean bl = blockState.getBlock() == this && blockState.get(HALF) == DoorBlock.Half.LOWER;
        boolean bl2 = blockState3.getBlock() == this && blockState3.get(HALF) == DoorBlock.Half.LOWER;
        if ((!bl || bl2) && i <= 0) {
            if ((!bl2 || bl) && i >= 0) {
                int j = direction.getOffsetX();
                int k = direction.getOffsetZ();
                float f = blockPlaceContext.getFaceX();
                float g = blockPlaceContext.getFaceZ();
                return (j >= 0 || !(g < 0.5F)) && (j <= 0 || !(g > 0.5F)) && (k >= 0 || !(f > 0.5F)) && (k <= 0 || !(f < 0.5F))
                    ? DoorBlock.Hinge.LEFT
                    : DoorBlock.Hinge.RIGHT;
            } else {
                return DoorBlock.Hinge.LEFT;
            }
        } else {
            return DoorBlock.Hinge.RIGHT;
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
        if (this.material == Material.IRON) {
            return false;
        }

        blockState = blockState.next(OPEN);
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
            || world.hasNeighborSignal(blockPos.offset(blockState.get(HALF) == DoorBlock.Half.LOWER ? Direction.UP : Direction.DOWN));
        if (block != this && bl != blockState.get(POWERED)) {
            if (bl != blockState.get(OPEN)) {
                this.playSound(world, blockPos, bl);
            }

            world.setBlockState(blockPos, blockState.set(POWERED, bl).set(OPEN, bl), 2);
        }
    }

    @Override
    public boolean canBePlaced(BlockState blockState, World world, BlockPos blockPos) {
        BlockState blockState2 = world.getBlockState(blockPos.down());
        return blockState.get(HALF) == DoorBlock.Half.LOWER ? blockState2.isFullBlock() : blockState2.getBlock() == this;
    }

    private void playSound(World world, BlockPos blockPos, boolean bl) {
        world.doEvent(null, bl ? this.getOpeningSound() : this.getClosingSound(), blockPos, 0);
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return blockState.get(HALF) == DoorBlock.Half.UPPER ? Items.AIR : super.getDropItem(blockState, world, blockPos, i);
    }

    @Override
    public PistonMoveBehavior getPistonMoveBehavior(BlockState blockState) {
        return PistonMoveBehavior.DESTROY;
    }

    @Environment(EnvType.CLIENT)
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
        return blockMirror == BlockMirror.NONE ? blockState : blockState.rotate(blockMirror.rotation(blockState.get(FACING))).next(HINGE);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, HALF, FACING, OPEN, HINGE, POWERED);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    public enum Half implements StringSerializable {
        UPPER,
        LOWER;

        @Override
        public String toString() {
            return this.serializeToString();
        }

        @Override
        public String serializeToString() {
            return this == UPPER ? "upper" : "lower";
        }
    }

    public enum Hinge implements StringSerializable {
        LEFT,
        RIGHT;

        @Override
        public String toString() {
            return this.serializeToString();
        }

        @Override
        public String serializeToString() {
            return this == LEFT ? "left" : "right";
        }
    }
}

