package net.minecraft.block;

import javax.annotation.Nullable;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class LeverBlock extends Block {
    public static final EnumProperty<LeverBlock.Facing> FACING = EnumProperty.of("facing", LeverBlock.Facing.class);
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    protected static final Box NORTH_SHAPE = new Box(0.3125, 0.2F, 0.625, 0.6875, 0.8F, 1.0);
    protected static final Box SOUTH_SHAPE = new Box(0.3125, 0.2F, 0.0, 0.6875, 0.8F, 0.375);
    protected static final Box WEST_SHAPE = new Box(0.625, 0.2F, 0.3125, 1.0, 0.8F, 0.6875);
    protected static final Box EAST_SHAPE = new Box(0.0, 0.2F, 0.3125, 0.375, 0.8F, 0.6875);
    protected static final Box CEILING_SHAPE = new Box(0.25, 0.0, 0.25, 0.75, 0.6F, 0.75);
    protected static final Box FLOOR_SHAPE = new Box(0.25, 0.4F, 0.25, 0.75, 1.0, 0.75);

    protected LeverBlock() {
        super(Material.DECORATION);
        this.setDefaultState(this.stateDefinition.any().set(FACING, LeverBlock.Facing.NORTH).set(POWERED, false));
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Nullable
    @Override
    public Box getCollisionShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return EMPTY_BLOCK_SHAPE;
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
    public boolean canBePlaced(World world, BlockPos blockPos, Direction direction) {
        return canSurvive(world, blockPos, direction.getOpposite());
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        for (Direction direction : Direction.values()) {
            if (canSurvive(world, blockPos, direction)) {
                return true;
            }
        }

        return false;
    }

    protected static boolean canSurvive(World world, BlockPos blockPos, Direction direction) {
        return ButtonBlock.canSurvive(world, blockPos, direction);
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        BlockState blockState = this.defaultState().set(POWERED, false);
        if (canSurvive(world, blockPos, direction.getOpposite())) {
            return blockState.set(FACING, LeverBlock.Facing.byAttachmentAndFacing(direction, livingEntity.getHorizontalFacing()));
        }

        for (Direction direction2 : Direction.Plane.HORIZONTAL) {
            if (direction2 != direction && canSurvive(world, blockPos, direction2.getOpposite())) {
                return blockState.set(FACING, LeverBlock.Facing.byAttachmentAndFacing(direction2, livingEntity.getHorizontalFacing()));
            }
        }

        return world.getBlockState(blockPos.down()).isFullBlock()
            ? blockState.set(FACING, LeverBlock.Facing.byAttachmentAndFacing(Direction.UP, livingEntity.getHorizontalFacing()))
            : blockState;
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (this.canSurviveOrBreak(world, blockPos, blockState) && !canSurvive(world, blockPos, blockState.get(FACING).getAttachmentDirection().getOpposite())) {
            this.dropItems(world, blockPos, blockState, 0);
            world.removeBlock(blockPos);
        }
    }

    private boolean canSurviveOrBreak(World world, BlockPos blockPos, BlockState blockState) {
        if (this.canBePlaced(world, blockPos)) {
            return true;
        }

        this.dropItems(world, blockPos, blockState, 0);
        world.removeBlock(blockPos);
        return false;
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        switch ((LeverBlock.Facing)blockState.get(FACING)) {
            case EAST:
            default:
                return EAST_SHAPE;
            case WEST:
                return WEST_SHAPE;
            case SOUTH:
                return SOUTH_SHAPE;
            case NORTH:
                return NORTH_SHAPE;
            case UP_Z:
            case UP_X:
                return CEILING_SHAPE;
            case DOWN_X:
            case DOWN_Z:
                return FLOOR_SHAPE;
        }
    }

    @Override
    public boolean use(
        World world,
        BlockPos blockPos,
        BlockState blockState,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        if (world.isClient) {
            return true;
        }

        blockState = blockState.next(POWERED);
        world.setBlockState(blockPos, blockState, 3);
        float i = blockState.get(POWERED) ? 0.6F : 0.5F;
        world.playSound(null, blockPos, SoundEvents.BLOCK_LEVER_CLICK, SoundCategory.BLOCKS, 0.3F, i);
        world.updateNeighbors(blockPos, this, false);
        Direction direction2 = blockState.get(FACING).getAttachmentDirection();
        world.updateNeighbors(blockPos.offset(direction2.getOpposite()), this, false);
        return true;
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        if (blockState.get(POWERED)) {
            world.updateNeighbors(blockPos, this, false);
            Direction direction = blockState.get(FACING).getAttachmentDirection();
            world.updateNeighbors(blockPos.offset(direction.getOpposite()), this, false);
        }

        super.onRemoved(world, blockPos, blockState);
    }

    @Override
    public int getSignal(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return blockState.get(POWERED) ? 15 : 0;
    }

    @Override
    public int getDirectSignal(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        if (!blockState.get(POWERED)) {
            return 0;
        } else {
            return blockState.get(FACING).getAttachmentDirection() == direction ? 15 : 0;
        }
    }

    @Override
    public boolean isSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(FACING, LeverBlock.Facing.byId(i & 7)).set(POWERED, (i & 8) > 0);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        i |= blockState.get(FACING).getId();
        if (blockState.get(POWERED)) {
            i |= 8;
        }

        return i;
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        switch (blockRotation) {
            case CLOCKWISE_180:
                switch ((LeverBlock.Facing)blockState.get(FACING)) {
                    case EAST:
                        return blockState.set(FACING, LeverBlock.Facing.WEST);
                    case WEST:
                        return blockState.set(FACING, LeverBlock.Facing.EAST);
                    case SOUTH:
                        return blockState.set(FACING, LeverBlock.Facing.NORTH);
                    case NORTH:
                        return blockState.set(FACING, LeverBlock.Facing.SOUTH);
                    default:
                        return blockState;
                }
            case COUNTERCLOCKWISE_90:
                switch ((LeverBlock.Facing)blockState.get(FACING)) {
                    case EAST:
                        return blockState.set(FACING, LeverBlock.Facing.NORTH);
                    case WEST:
                        return blockState.set(FACING, LeverBlock.Facing.SOUTH);
                    case SOUTH:
                        return blockState.set(FACING, LeverBlock.Facing.EAST);
                    case NORTH:
                        return blockState.set(FACING, LeverBlock.Facing.WEST);
                    case UP_Z:
                        return blockState.set(FACING, LeverBlock.Facing.UP_X);
                    case UP_X:
                        return blockState.set(FACING, LeverBlock.Facing.UP_Z);
                    case DOWN_X:
                        return blockState.set(FACING, LeverBlock.Facing.DOWN_Z);
                    case DOWN_Z:
                        return blockState.set(FACING, LeverBlock.Facing.DOWN_X);
                }
            case CLOCKWISE_90:
                switch ((LeverBlock.Facing)blockState.get(FACING)) {
                    case EAST:
                        return blockState.set(FACING, LeverBlock.Facing.SOUTH);
                    case WEST:
                        return blockState.set(FACING, LeverBlock.Facing.NORTH);
                    case SOUTH:
                        return blockState.set(FACING, LeverBlock.Facing.WEST);
                    case NORTH:
                        return blockState.set(FACING, LeverBlock.Facing.EAST);
                    case UP_Z:
                        return blockState.set(FACING, LeverBlock.Facing.UP_X);
                    case UP_X:
                        return blockState.set(FACING, LeverBlock.Facing.UP_Z);
                    case DOWN_X:
                        return blockState.set(FACING, LeverBlock.Facing.DOWN_Z);
                    case DOWN_Z:
                        return blockState.set(FACING, LeverBlock.Facing.DOWN_X);
                }
            default:
                return blockState;
        }
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState.rotate(blockMirror.rotation(blockState.get(FACING).getAttachmentDirection()));
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, POWERED);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    public enum Facing implements StringSerializable {
        DOWN_X(0, "down_x", Direction.DOWN),
        EAST(1, "east", Direction.EAST),
        WEST(2, "west", Direction.WEST),
        SOUTH(3, "south", Direction.SOUTH),
        NORTH(4, "north", Direction.NORTH),
        UP_Z(5, "up_z", Direction.UP),
        UP_X(6, "up_x", Direction.UP),
        DOWN_Z(7, "down_z", Direction.DOWN);

        private static final LeverBlock.Facing[] BY_ID = new LeverBlock.Facing[values().length];
        private final int id;
        private final String key;
        private final Direction attachmentDir;

        Facing(int i, String string, Direction direction) {
            this.id = i;
            this.key = string;
            this.attachmentDir = direction;
        }

        public int getId() {
            return this.id;
        }

        public Direction getAttachmentDirection() {
            return this.attachmentDir;
        }

        @Override
        public String toString() {
            return this.key;
        }

        public static LeverBlock.Facing byId(int i) {
            if (i < 0 || i >= BY_ID.length) {
                i = 0;
            }

            return BY_ID[i];
        }

        public static LeverBlock.Facing byAttachmentAndFacing(Direction direction, Direction direction2) {
            switch (direction) {
                case DOWN:
                    switch (direction2.getAxis()) {
                        case X:
                            return DOWN_X;
                        case Z:
                            return DOWN_Z;
                        default:
                            throw new IllegalArgumentException("Invalid entityFacing " + direction2 + " for facing " + direction);
                    }
                case UP:
                    switch (direction2.getAxis()) {
                        case X:
                            return UP_X;
                        case Z:
                            return UP_Z;
                        default:
                            throw new IllegalArgumentException("Invalid entityFacing " + direction2 + " for facing " + direction);
                    }
                case NORTH:
                    return NORTH;
                case SOUTH:
                    return SOUTH;
                case WEST:
                    return WEST;
                case EAST:
                    return EAST;
                default:
                    throw new IllegalArgumentException("Invalid facing: " + direction);
            }
        }

        @Override
        public String serializeToString() {
            return this.key;
        }

        static {
            for (LeverBlock.Facing facing : values()) {
                BY_ID[facing.getId()] = facing;
            }
        }
    }
}

