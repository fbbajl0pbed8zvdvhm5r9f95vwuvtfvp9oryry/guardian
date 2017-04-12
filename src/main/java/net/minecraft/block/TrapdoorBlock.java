package net.minecraft.block;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class TrapdoorBlock extends Block {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    public static final BooleanProperty OPEN = BooleanProperty.of("open");
    public static final EnumProperty<TrapdoorBlock.Half> HALF = EnumProperty.of("half", TrapdoorBlock.Half.class);
    protected static final Box EAST_SHAPE = new Box(0.0, 0.0, 0.0, 0.1875, 1.0, 1.0);
    protected static final Box WEST_SHAPE = new Box(0.8125, 0.0, 0.0, 1.0, 1.0, 1.0);
    protected static final Box SOUTH_SHAPE = new Box(0.0, 0.0, 0.0, 1.0, 1.0, 0.1875);
    protected static final Box NORTH_SHAPE = new Box(0.0, 0.0, 0.8125, 1.0, 1.0, 1.0);
    protected static final Box BOTTOM_SHAPE = new Box(0.0, 0.0, 0.0, 1.0, 0.1875, 1.0);
    protected static final Box TOP_SHAPE = new Box(0.0, 0.8125, 0.0, 1.0, 1.0, 1.0);

    protected TrapdoorBlock(Material material) {
        super(material);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(OPEN, false).set(HALF, TrapdoorBlock.Half.BOTTOM));
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        Box box;
        if (blockState.get(OPEN)) {
            switch ((Direction)blockState.get(FACING)) {
                case NORTH:
                default:
                    box = NORTH_SHAPE;
                    break;
                case SOUTH:
                    box = SOUTH_SHAPE;
                    break;
                case WEST:
                    box = WEST_SHAPE;
                    break;
                case EAST:
                    box = EAST_SHAPE;
            }
        } else if (blockState.get(HALF) == TrapdoorBlock.Half.TOP) {
            box = TOP_SHAPE;
        } else {
            box = BOTTOM_SHAPE;
        }

        return box;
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
        return !worldView.getBlockState(blockPos).get(OPEN);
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
        if (this.material == Material.IRON) {
            return false;
        }

        blockState = blockState.next(OPEN);
        world.setBlockState(blockPos, blockState, 2);
        this.doWorldEvent(playerEntity, world, blockPos, blockState.get(OPEN));
        return true;
    }

    protected void doWorldEvent(@Nullable PlayerEntity playerEntity, World world, BlockPos blockPos, boolean bl) {
        if (bl) {
            int i = this.material == Material.IRON ? 1037 : 1007;
            world.doEvent(playerEntity, i, blockPos, 0);
        } else {
            int j = this.material == Material.IRON ? 1036 : 1013;
            world.doEvent(playerEntity, j, blockPos, 0);
        }
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (!world.isClient) {
            boolean bl = world.hasNeighborSignal(blockPos);
            if (bl || block.defaultState().isSignalSource()) {
                boolean bl2 = blockState.get(OPEN);
                if (bl2 != bl) {
                    world.setBlockState(blockPos, blockState.set(OPEN, bl), 2);
                    this.doWorldEvent(null, world, blockPos, bl);
                }
            }
        }
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        BlockState blockState = this.defaultState();
        if (direction.getAxis().isHorizontal()) {
            blockState = blockState.set(FACING, direction).set(OPEN, false);
            blockState = blockState.set(HALF, g > 0.5F ? TrapdoorBlock.Half.TOP : TrapdoorBlock.Half.BOTTOM);
        } else {
            blockState = blockState.set(FACING, livingEntity.getHorizontalFacing().getOpposite()).set(OPEN, false);
            blockState = blockState.set(HALF, direction == Direction.UP ? TrapdoorBlock.Half.BOTTOM : TrapdoorBlock.Half.TOP);
        }

        if (world.hasNeighborSignal(blockPos)) {
            blockState = blockState.set(OPEN, true);
        }

        return blockState;
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos, Direction direction) {
        return true;
    }

    protected static Direction getFacing(int i) {
        switch (i & 3) {
            case 0:
                return Direction.NORTH;
            case 1:
                return Direction.SOUTH;
            case 2:
                return Direction.WEST;
            case 3:
            default:
                return Direction.EAST;
        }
    }

    protected static int getMetadataClosed(Direction direction) {
        switch (direction) {
            case NORTH:
                return 0;
            case SOUTH:
                return 1;
            case WEST:
                return 2;
            case EAST:
            default:
                return 3;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState()
            .set(FACING, getFacing(i))
            .set(OPEN, (i & 4) != 0)
            .set(HALF, (i & 8) == 0 ? TrapdoorBlock.Half.BOTTOM : TrapdoorBlock.Half.TOP);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        i |= getMetadataClosed(blockState.get(FACING));
        if (blockState.get(OPEN)) {
            i |= 4;
        }

        if (blockState.get(HALF) == TrapdoorBlock.Half.TOP) {
            i |= 8;
        }

        return i;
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
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, OPEN, HALF);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return (
                    direction == Direction.UP && blockState.get(HALF) == TrapdoorBlock.Half.TOP
                        || direction == Direction.DOWN && blockState.get(HALF) == TrapdoorBlock.Half.BOTTOM
                )
                && !blockState.get(OPEN)
            ? FaceShape.SOLID
            : FaceShape.UNDEFINED;
    }

    public enum Half implements StringSerializable {
        TOP("top"),
        BOTTOM("bottom");

        private final String key;

        Half(String string) {
            this.key = string;
        }

        @Override
        public String toString() {
            return this.key;
        }

        @Override
        public String serializeToString() {
            return this.key;
        }
    }
}

