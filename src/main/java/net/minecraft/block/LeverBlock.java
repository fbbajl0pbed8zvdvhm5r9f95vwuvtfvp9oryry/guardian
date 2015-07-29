package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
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

    protected LeverBlock() {
        super(Material.DECORATION);
        this.setDefaultState(this.stateDefinition.any().set(FACING, LeverBlock.Facing.NORTH).set(POWERED, false));
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public Box getCollisionShape(World world, BlockPos blockPos, BlockState blockState) {
        return null;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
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

        return World.hasSolidTop(world, blockPos.down())
            ? blockState.set(FACING, LeverBlock.Facing.byAttachmentAndFacing(Direction.UP, livingEntity.getHorizontalFacing()))
            : blockState;
    }

    @Override
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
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
    public void updateShape(WorldView worldView, BlockPos blockPos) {
        float f = 0.1875F;
        switch ((LeverBlock.Facing)worldView.getBlockState(blockPos).get(FACING)) {
            case EAST:
                this.setShape(0.0F, 0.2F, 0.5F - f, f * 2.0F, 0.8F, 0.5F + f);
                break;
            case WEST:
                this.setShape(1.0F - f * 2.0F, 0.2F, 0.5F - f, 1.0F, 0.8F, 0.5F + f);
                break;
            case SOUTH:
                this.setShape(0.5F - f, 0.2F, 0.0F, 0.5F + f, 0.8F, f * 2.0F);
                break;
            case NORTH:
                this.setShape(0.5F - f, 0.2F, 1.0F - f * 2.0F, 0.5F + f, 0.8F, 1.0F);
                break;
            case UP_Z:
            case UP_X:
                f = 0.25F;
                this.setShape(0.5F - f, 0.0F, 0.5F - f, 0.5F + f, 0.6F, 0.5F + f);
                break;
            case DOWN_X:
            case DOWN_Z:
                f = 0.25F;
                this.setShape(0.5F - f, 0.4F, 0.5F - f, 0.5F + f, 1.0F, 0.5F + f);
        }
    }

    @Override
    public boolean use(
        World world,
        BlockPos blockPos,
        BlockState blockState,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        ItemStack itemStack,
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
        world.playSound(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, "random.click", 0.3F, blockState.get(POWERED) ? 0.6F : 0.5F);
        world.updateNeighbors(blockPos, this);
        Direction direction2 = blockState.get(FACING).getAttachmentDirection();
        world.updateNeighbors(blockPos.offset(direction2.getOpposite()), this);
        return true;
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        if (blockState.get(POWERED)) {
            world.updateNeighbors(blockPos, this);
            Direction direction = blockState.get(FACING).getAttachmentDirection();
            world.updateNeighbors(blockPos.offset(direction.getOpposite()), this);
        }

        super.onRemoved(world, blockPos, blockState);
    }

    @Override
    public int getSignal(WorldView worldView, BlockPos blockPos, BlockState blockState, Direction direction) {
        return blockState.get(POWERED) ? 15 : 0;
    }

    @Override
    public int getDirectSignal(WorldView worldView, BlockPos blockPos, BlockState blockState, Direction direction) {
        if (!blockState.get(POWERED)) {
            return 0;
        } else {
            return blockState.get(FACING).getAttachmentDirection() == direction ? 15 : 0;
        }
    }

    @Override
    public boolean isSignalSource() {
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
    public BlockState rotate(BlockState blockState, Block.Rotation rotation) {
        if (blockState.getBlock() != this) {
            return blockState;
        }

        switch (rotation) {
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
    public BlockState mirror(BlockState blockState, Block.Mirror mirror) {
        return blockState.getBlock() != this ? blockState : this.rotate(blockState, mirror.rotation(blockState.get(FACING).getAttachmentDirection()));
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, POWERED);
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

