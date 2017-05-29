package net.minecraft.block;

import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.Entity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class PaneBlock extends Block {
    public static final BooleanProperty NORTH = BooleanProperty.of("north");
    public static final BooleanProperty EAST = BooleanProperty.of("east");
    public static final BooleanProperty SOUTH = BooleanProperty.of("south");
    public static final BooleanProperty WEST = BooleanProperty.of("west");
    protected static final Box[] SHAPES = new Box[]{
        new Box(0.4375, 0.0, 0.4375, 0.5625, 1.0, 0.5625),
        new Box(0.4375, 0.0, 0.4375, 0.5625, 1.0, 1.0),
        new Box(0.0, 0.0, 0.4375, 0.5625, 1.0, 0.5625),
        new Box(0.0, 0.0, 0.4375, 0.5625, 1.0, 1.0),
        new Box(0.4375, 0.0, 0.0, 0.5625, 1.0, 0.5625),
        new Box(0.4375, 0.0, 0.0, 0.5625, 1.0, 1.0),
        new Box(0.0, 0.0, 0.0, 0.5625, 1.0, 0.5625),
        new Box(0.0, 0.0, 0.0, 0.5625, 1.0, 1.0),
        new Box(0.4375, 0.0, 0.4375, 1.0, 1.0, 0.5625),
        new Box(0.4375, 0.0, 0.4375, 1.0, 1.0, 1.0),
        new Box(0.0, 0.0, 0.4375, 1.0, 1.0, 0.5625),
        new Box(0.0, 0.0, 0.4375, 1.0, 1.0, 1.0),
        new Box(0.4375, 0.0, 0.0, 1.0, 1.0, 0.5625),
        new Box(0.4375, 0.0, 0.0, 1.0, 1.0, 1.0),
        new Box(0.0, 0.0, 0.0, 1.0, 1.0, 0.5625),
        new Box(0.0, 0.0, 0.0, 1.0, 1.0, 1.0)
    };
    private final boolean hasDrops;

    protected PaneBlock(Material material, boolean bl) {
        super(material);
        this.setDefaultState(this.stateDefinition.any().set(NORTH, false).set(EAST, false).set(SOUTH, false).set(WEST, false));
        this.hasDrops = bl;
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public void addCollisions(BlockState blockState, World world, BlockPos blockPos, Box box, List<Box> list, @Nullable Entity entity, boolean bl) {
        if (!bl) {
            blockState = this.resolveVirtualProperties(blockState, world, blockPos);
        }

        addCollision(blockPos, box, list, SHAPES[0]);
        if (blockState.get(NORTH)) {
            addCollision(blockPos, box, list, SHAPES[getShapeIndex(Direction.NORTH)]);
        }

        if (blockState.get(SOUTH)) {
            addCollision(blockPos, box, list, SHAPES[getShapeIndex(Direction.SOUTH)]);
        }

        if (blockState.get(EAST)) {
            addCollision(blockPos, box, list, SHAPES[getShapeIndex(Direction.EAST)]);
        }

        if (blockState.get(WEST)) {
            addCollision(blockPos, box, list, SHAPES[getShapeIndex(Direction.WEST)]);
        }
    }

    private static int getShapeIndex(Direction direction) {
        return 1 << direction.getIdHorizontal();
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        blockState = this.resolveVirtualProperties(blockState, worldView, blockPos);
        return SHAPES[getShapeIndex(blockState)];
    }

    private static int getShapeIndex(BlockState blockState) {
        int i = 0;
        if (blockState.get(NORTH)) {
            i |= getShapeIndex(Direction.NORTH);
        }

        if (blockState.get(EAST)) {
            i |= getShapeIndex(Direction.EAST);
        }

        if (blockState.get(SOUTH)) {
            i |= getShapeIndex(Direction.SOUTH);
        }

        if (blockState.get(WEST)) {
            i |= getShapeIndex(Direction.WEST);
        }

        return i;
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return blockState.set(NORTH, this.shouldConnectTo(worldView, worldView.getBlockState(blockPos.north()), blockPos.north(), Direction.SOUTH))
            .set(SOUTH, this.shouldConnectTo(worldView, worldView.getBlockState(blockPos.south()), blockPos.south(), Direction.NORTH))
            .set(WEST, this.shouldConnectTo(worldView, worldView.getBlockState(blockPos.west()), blockPos.west(), Direction.EAST))
            .set(EAST, this.shouldConnectTo(worldView, worldView.getBlockState(blockPos.east()), blockPos.east(), Direction.WEST));
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return !this.hasDrops ? Items.AIR : super.getDropItem(blockState, random, i);
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return worldView.getBlockState(blockPos.offset(direction)).getBlock() == this
            ? false
            : super.shouldRenderFace(blockState, worldView, blockPos, direction);
    }

    public final boolean shouldConnectTo(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        Block block = blockState.getBlock();
        FaceShape faceShape = blockState.getFaceShape(worldView, blockPos, direction);
        return !shouldConnectTo(block) && faceShape == FaceShape.SOLID || faceShape == FaceShape.MIDDLE_POLE_THIN;
    }

    protected static boolean shouldConnectTo(Block block) {
        return block instanceof ShulkerBoxBlock
            || block instanceof AbstractLeavesBlock
            || block == Blocks.BEACON
            || block == Blocks.CAULDRON
            || block == Blocks.GLOWSTONE
            || block == Blocks.ICE
            || block == Blocks.SEA_LANTERN
            || block == Blocks.PISTON
            || block == Blocks.STICKY_PISTON
            || block == Blocks.PISTON_HEAD
            || block == Blocks.MELON_BLOCK
            || block == Blocks.PUMPKIN
            || block == Blocks.LIT_PUMPKIN
            || block == Blocks.BARRIER;
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return true;
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT_MIPPED;
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        switch (blockRotation) {
            case CLOCKWISE_180:
                return blockState.set(NORTH, blockState.get(SOUTH))
                    .set(EAST, blockState.get(WEST))
                    .set(SOUTH, blockState.get(NORTH))
                    .set(WEST, blockState.get(EAST));
            case COUNTERCLOCKWISE_90:
                return blockState.set(NORTH, blockState.get(EAST))
                    .set(EAST, blockState.get(SOUTH))
                    .set(SOUTH, blockState.get(WEST))
                    .set(WEST, blockState.get(NORTH));
            case CLOCKWISE_90:
                return blockState.set(NORTH, blockState.get(WEST))
                    .set(EAST, blockState.get(NORTH))
                    .set(SOUTH, blockState.get(EAST))
                    .set(WEST, blockState.get(SOUTH));
            default:
                return blockState;
        }
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        switch (blockMirror) {
            case LEFT_RIGHT:
                return blockState.set(NORTH, blockState.get(SOUTH)).set(SOUTH, blockState.get(NORTH));
            case FRONT_BACK:
                return blockState.set(EAST, blockState.get(WEST)).set(WEST, blockState.get(EAST));
            default:
                return super.mirror(blockState, blockMirror);
        }
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, NORTH, EAST, WEST, SOUTH);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return direction != Direction.UP && direction != Direction.DOWN ? FaceShape.MIDDLE_POLE_THIN : FaceShape.CENTER_SMALL;
    }
}

