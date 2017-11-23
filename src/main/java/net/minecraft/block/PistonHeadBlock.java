package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class PistonHeadBlock extends FacingBlock {
    public static final EnumProperty<PistonHeadBlock.Type> TYPE = EnumProperty.of("type", PistonHeadBlock.Type.class);
    public static final BooleanProperty SHORT = BooleanProperty.of("short");
    protected static final VoxelShape EAST_SHAPE = VoxelShapes.block(0.75, 0.0, 0.0, 1.0, 1.0, 1.0);
    protected static final VoxelShape WEST_SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 0.25, 1.0, 1.0);
    protected static final VoxelShape SOUTH_SHAPE = VoxelShapes.block(0.0, 0.0, 0.75, 1.0, 1.0, 1.0);
    protected static final VoxelShape NORTH_SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 1.0, 0.25);
    protected static final VoxelShape UP_SHAPE = VoxelShapes.block(0.0, 0.75, 0.0, 1.0, 1.0, 1.0);
    protected static final VoxelShape DOWN_SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.25, 1.0);
    protected static final VoxelShape UP_ARM_SHAPE = VoxelShapes.block(0.375, -0.25, 0.375, 0.625, 0.75, 0.625);
    protected static final VoxelShape DOWN_ARM_SHAPE = VoxelShapes.block(0.375, 0.25, 0.375, 0.625, 1.25, 0.625);
    protected static final VoxelShape SOUTH_ARM_SHAPE = VoxelShapes.block(0.375, 0.375, -0.25, 0.625, 0.625, 0.75);
    protected static final VoxelShape NORTH_ARM_SHAPE = VoxelShapes.block(0.375, 0.375, 0.25, 0.625, 0.625, 1.25);
    protected static final VoxelShape EAST_ARM_SHAPE = VoxelShapes.block(-0.25, 0.375, 0.375, 0.75, 0.625, 0.625);
    protected static final VoxelShape WEST_ARM_SHAPE = VoxelShapes.block(0.25, 0.375, 0.375, 1.25, 0.625, 0.625);
    protected static final VoxelShape SHORT_UP_ARM_SHAPE = VoxelShapes.block(0.375, 0.0, 0.375, 0.625, 0.75, 0.625);
    protected static final VoxelShape SHORT_DOWN_ARM_SHAPE = VoxelShapes.block(0.375, 0.25, 0.375, 0.625, 1.0, 0.625);
    protected static final VoxelShape SHORT_SOUTH_ARM_SHAPE = VoxelShapes.block(0.375, 0.375, 0.0, 0.625, 0.625, 0.75);
    protected static final VoxelShape SHORT_NORTH_ARM_SHAPE = VoxelShapes.block(0.375, 0.375, 0.25, 0.625, 0.625, 1.0);
    protected static final VoxelShape SHORT_EAST_ARM_SHAPE = VoxelShapes.block(0.0, 0.375, 0.375, 0.75, 0.625, 0.625);
    protected static final VoxelShape SHORT_WEST_ARM_SHAPE = VoxelShapes.block(0.25, 0.375, 0.375, 1.0, 0.625, 0.625);

    public PistonHeadBlock() {
        super(Material.PISTON);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(TYPE, PistonHeadBlock.Type.DEFAULT).set(SHORT, false));
        this.setSounds(BlockSounds.STONE);
        this.setStrength(0.5F);
    }

    private VoxelShape getHeadShape(BlockState blockState) {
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
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return VoxelShapes.or(this.getHeadShape(blockState), this.getArmShape(blockState));
    }

    private VoxelShape getArmShape(BlockState blockState) {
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
        if (!world.isClient && playerEntity.abilities.creativeMode) {
            BlockPos blockPos2 = blockPos.offset(blockState.get(FACING).getOpposite());
            Block block = world.getBlockState(blockPos2).getBlock();
            if (block == Blocks.PISTON || block == Blocks.STICKY_PISTON) {
                world.removeBlock(blockPos2);
            }
        }

        super.beforeMinedByPlayer(world, blockPos, blockState, playerEntity);
    }

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState.getBlock() != blockState2.getBlock()) {
            super.onRemoved(blockState, world, blockPos, blockState2);
            Direction direction = blockState.get(FACING).getOpposite();
            blockPos = blockPos.offset(direction);
            BlockState blockState3 = world.getBlockState(blockPos);
            if ((blockState3.getBlock() == Blocks.PISTON || blockState3.getBlock() == Blocks.STICKY_PISTON) && blockState3.get(PistonBaseBlock.EXTENDED)) {
                blockState3.dropItems(world, blockPos, 0);
                world.removeBlock(blockPos);
            }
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
    public int getBaseDropCount(BlockState blockState, Random random) {
        return 0;
    }

    @Override
    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, World world, BlockPos blockPos, BlockPos blockPos2) {
        return direction.getOpposite() == blockState.get(FACING) && !blockState.getOutlineShape(world, blockPos)
            ? Blocks.AIR.defaultState()
            : super.updateShape(blockState, direction, blockState2, world, blockPos, blockPos2);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, World world, BlockPos blockPos) {
        Block block = world.getBlockState(blockPos.offset(blockState.get(FACING).getOpposite())).getBlock();
        return block == Blocks.PISTON || block == Blocks.STICKY_PISTON;
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (blockState.getOutlineShape(world, blockPos)) {
            BlockPos blockPos3 = blockPos.offset(blockState.get(FACING).getOpposite());
            world.getBlockState(blockPos3).neighborChanged(world, blockPos3, block, blockPos2);
        }
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(blockState.get(TYPE) == PistonHeadBlock.Type.STICKY ? Blocks.STICKY_PISTON : Blocks.PISTON);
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

