package net.minecraft.block;

import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class PistonHeadBlock extends FacingBlock {
    public static final EnumProperty<PistonHeadBlock.Type> TYPE = EnumProperty.of("type", PistonHeadBlock.Type.class);
    public static final BooleanProperty SHORT = BooleanProperty.of("short");
    protected static final Box EAST_SHAPE = new Box(0.75, 0.0, 0.0, 1.0, 1.0, 1.0);
    protected static final Box WEST_SHAPE = new Box(0.0, 0.0, 0.0, 0.25, 1.0, 1.0);
    protected static final Box SOUTH_SHAPE = new Box(0.0, 0.0, 0.75, 1.0, 1.0, 1.0);
    protected static final Box NORTH_SHAPE = new Box(0.0, 0.0, 0.0, 1.0, 1.0, 0.25);
    protected static final Box UP_SHAPE = new Box(0.0, 0.75, 0.0, 1.0, 1.0, 1.0);
    protected static final Box DOWN_SHAPE = new Box(0.0, 0.0, 0.0, 1.0, 0.25, 1.0);
    protected static final Box UP_ARM_SHAPE = new Box(0.375, -0.25, 0.375, 0.625, 0.75, 0.625);
    protected static final Box DOWN_ARM_SHAPE = new Box(0.375, 0.25, 0.375, 0.625, 1.25, 0.625);
    protected static final Box SOUTH_ARM_SHAPE = new Box(0.375, 0.375, -0.25, 0.625, 0.625, 0.75);
    protected static final Box NORTH_ARM_SHAPE = new Box(0.375, 0.375, 0.25, 0.625, 0.625, 1.25);
    protected static final Box EAST_ARM_SHAPE = new Box(-0.25, 0.375, 0.375, 0.75, 0.625, 0.625);
    protected static final Box WEST_ARM_SHAPE = new Box(0.25, 0.375, 0.375, 1.25, 0.625, 0.625);
    protected static final Box SHORT_UP_ARM_SHAPE = new Box(0.375, 0.0, 0.375, 0.625, 0.75, 0.625);
    protected static final Box SHORT_DOWN_ARM_SHAPE = new Box(0.375, 0.25, 0.375, 0.625, 1.0, 0.625);
    protected static final Box SHORT_SOUTH_ARM_SHAPE = new Box(0.375, 0.375, 0.0, 0.625, 0.625, 0.75);
    protected static final Box SHORT_NORTH_ARM_SHAPE = new Box(0.375, 0.375, 0.25, 0.625, 0.625, 1.0);
    protected static final Box SHORT_EAST_ARM_SHAPE = new Box(0.0, 0.375, 0.375, 0.75, 0.625, 0.625);
    protected static final Box SHORT_WEST_ARM_SHAPE = new Box(0.25, 0.375, 0.375, 1.0, 0.625, 0.625);

    public PistonHeadBlock() {
        super(Material.PISTON);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(TYPE, PistonHeadBlock.Type.DEFAULT).set(SHORT, false));
        this.setSounds(BlockSounds.STONE);
        this.setStrength(0.5F);
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        switch ((Direction)blockState.get(FACING)) {
            case DOWN:
            default:
                return DOWN_SHAPE;
            case UP:
                return UP_SHAPE;
            case NORTH:
                return NORTH_SHAPE;
            case SOUTH:
                return SOUTH_SHAPE;
            case WEST:
                return WEST_SHAPE;
            case EAST:
                return EAST_SHAPE;
        }
    }

    @Override
    public void addCollisions(BlockState blockState, World world, BlockPos blockPos, Box box, List<Box> list, @Nullable Entity entity, boolean bl) {
        addCollision(blockPos, box, list, blockState.getShape(world, blockPos));
        addCollision(blockPos, box, list, this.getArmShape(blockState));
    }

    private Box getArmShape(BlockState blockState) {
        boolean bl = blockState.get(SHORT);
        switch ((Direction)blockState.get(FACING)) {
            case DOWN:
            default:
                return bl ? SHORT_DOWN_ARM_SHAPE : DOWN_ARM_SHAPE;
            case UP:
                return bl ? SHORT_UP_ARM_SHAPE : UP_ARM_SHAPE;
            case NORTH:
                return bl ? SHORT_NORTH_ARM_SHAPE : NORTH_ARM_SHAPE;
            case SOUTH:
                return bl ? SHORT_SOUTH_ARM_SHAPE : SOUTH_ARM_SHAPE;
            case WEST:
                return bl ? SHORT_WEST_ARM_SHAPE : WEST_ARM_SHAPE;
            case EAST:
                return bl ? SHORT_EAST_ARM_SHAPE : EAST_ARM_SHAPE;
        }
    }

    @Override
    public boolean isFullBlock(BlockState blockState) {
        return blockState.get(FACING) == Direction.UP;
    }

    @Override
    public void beforeMinedByPlayer(World world, BlockPos blockPos, BlockState blockState, PlayerEntity playerEntity) {
        if (playerEntity.abilities.creativeMode) {
            BlockPos blockPos2 = blockPos.offset(blockState.get(FACING).getOpposite());
            Block block = world.getBlockState(blockPos2).getBlock();
            if (block == Blocks.PISTON || block == Blocks.STICKY_PISTON) {
                world.removeBlock(blockPos2);
            }
        }

        super.beforeMinedByPlayer(world, blockPos, blockState, playerEntity);
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        super.onRemoved(world, blockPos, blockState);
        Direction direction = blockState.get(FACING).getOpposite();
        blockPos = blockPos.offset(direction);
        BlockState blockState2 = world.getBlockState(blockPos);
        if ((blockState2.getBlock() == Blocks.PISTON || blockState2.getBlock() == Blocks.STICKY_PISTON) && blockState2.get(PistonBaseBlock.EXTENDED)) {
            blockState2.getBlock().dropItems(world, blockPos, blockState2, 0);
            world.removeBlock(blockPos);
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
    public boolean canBePlaced(World world, BlockPos blockPos) {
        return false;
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos, Direction direction) {
        return false;
    }

    @Override
    public int getBaseDropCount(Random random) {
        return 0;
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        Direction direction = blockState.get(FACING);
        BlockPos blockPos3 = blockPos.offset(direction.getOpposite());
        BlockState blockState2 = world.getBlockState(blockPos3);
        if (blockState2.getBlock() != Blocks.PISTON && blockState2.getBlock() != Blocks.STICKY_PISTON) {
            world.removeBlock(blockPos);
        } else {
            blockState2.neighborChanged(world, blockPos3, block, blockPos2);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return true;
    }

    @Nullable
    public static Direction getFacing(int i) {
        int j = i & 7;
        return j > 5 ? null : Direction.byId(j);
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(blockState.get(TYPE) == PistonHeadBlock.Type.STICKY ? Blocks.STICKY_PISTON : Blocks.PISTON);
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(FACING, getFacing(i)).set(TYPE, (i & 8) > 0 ? PistonHeadBlock.Type.STICKY : PistonHeadBlock.Type.DEFAULT);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        i |= blockState.get(FACING).getId();
        if (blockState.get(TYPE) == PistonHeadBlock.Type.STICKY) {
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
        return new StateDefinition(this, FACING, TYPE, SHORT);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return direction == blockState.get(FACING) ? FaceShape.SOLID : FaceShape.UNDEFINED;
    }

    public enum Type implements StringSerializable {
        DEFAULT("normal"),
        STICKY("sticky");

        private final String key;

        Type(String string) {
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

