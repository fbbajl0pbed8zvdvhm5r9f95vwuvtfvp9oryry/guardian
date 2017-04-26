package net.minecraft.block;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.LeadItem;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class FenceBlock extends Block {
    public static final BooleanProperty NORTH = BooleanProperty.of("north");
    public static final BooleanProperty EAST = BooleanProperty.of("east");
    public static final BooleanProperty SOUTH = BooleanProperty.of("south");
    public static final BooleanProperty WEST = BooleanProperty.of("west");
    protected static final Box[] SHAPES = new Box[]{
        new Box(0.375, 0.0, 0.375, 0.625, 1.0, 0.625),
        new Box(0.375, 0.0, 0.375, 0.625, 1.0, 1.0),
        new Box(0.0, 0.0, 0.375, 0.625, 1.0, 0.625),
        new Box(0.0, 0.0, 0.375, 0.625, 1.0, 1.0),
        new Box(0.375, 0.0, 0.0, 0.625, 1.0, 0.625),
        new Box(0.375, 0.0, 0.0, 0.625, 1.0, 1.0),
        new Box(0.0, 0.0, 0.0, 0.625, 1.0, 0.625),
        new Box(0.0, 0.0, 0.0, 0.625, 1.0, 1.0),
        new Box(0.375, 0.0, 0.375, 1.0, 1.0, 0.625),
        new Box(0.375, 0.0, 0.375, 1.0, 1.0, 1.0),
        new Box(0.0, 0.0, 0.375, 1.0, 1.0, 0.625),
        new Box(0.0, 0.0, 0.375, 1.0, 1.0, 1.0),
        new Box(0.375, 0.0, 0.0, 1.0, 1.0, 0.625),
        new Box(0.375, 0.0, 0.0, 1.0, 1.0, 1.0),
        new Box(0.0, 0.0, 0.0, 1.0, 1.0, 0.625),
        new Box(0.0, 0.0, 0.0, 1.0, 1.0, 1.0)
    };
    public static final Box COLLISION_SHAPE = new Box(0.375, 0.0, 0.375, 0.625, 1.5, 0.625);
    public static final Box SOUTH_COLLISION_SHAPE = new Box(0.375, 0.0, 0.625, 0.625, 1.5, 1.0);
    public static final Box WEST_COLLISION_SHAPE = new Box(0.0, 0.0, 0.375, 0.375, 1.5, 0.625);
    public static final Box NORTH_COLLISION_SHAPE = new Box(0.375, 0.0, 0.0, 0.625, 1.5, 0.375);
    public static final Box EAST_COLLISION_SHAPE = new Box(0.625, 0.0, 0.375, 1.0, 1.5, 0.625);

    public FenceBlock(Material material, MapColor mapColor) {
        super(material, mapColor);
        this.setDefaultState(this.stateDefinition.any().set(NORTH, false).set(EAST, false).set(SOUTH, false).set(WEST, false));
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public void addCollisions(BlockState blockState, World world, BlockPos blockPos, Box box, List<Box> list, @Nullable Entity entity, boolean bl) {
        if (!bl) {
            blockState = blockState.resolveVirtualProperties(world, blockPos);
        }

        addCollision(blockPos, box, list, COLLISION_SHAPE);
        if (blockState.get(NORTH)) {
            addCollision(blockPos, box, list, NORTH_COLLISION_SHAPE);
        }

        if (blockState.get(EAST)) {
            addCollision(blockPos, box, list, EAST_COLLISION_SHAPE);
        }

        if (blockState.get(SOUTH)) {
            addCollision(blockPos, box, list, SOUTH_COLLISION_SHAPE);
        }

        if (blockState.get(WEST)) {
            addCollision(blockPos, box, list, WEST_COLLISION_SHAPE);
        }
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        blockState = this.resolveVirtualProperties(blockState, worldView, blockPos);
        return SHAPES[getShapeIndex(blockState)];
    }

    private static int getShapeIndex(BlockState blockState) {
        int i = 0;
        if (blockState.get(NORTH)) {
            i |= 1 << Direction.NORTH.getIdHorizontal();
        }

        if (blockState.get(EAST)) {
            i |= 1 << Direction.EAST.getIdHorizontal();
        }

        if (blockState.get(SOUTH)) {
            i |= 1 << Direction.SOUTH.getIdHorizontal();
        }

        if (blockState.get(WEST)) {
            i |= 1 << Direction.WEST.getIdHorizontal();
        }

        return i;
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
        return false;
    }

    public boolean shouldConnectTo(WorldView worldView, BlockPos blockPos, Direction direction) {
        BlockState blockState = worldView.getBlockState(blockPos);
        FaceShape faceShape = blockState.getFaceShape(worldView, blockPos, direction);
        Block block = blockState.getBlock();
        return !this.m_03176864(block) && faceShape == FaceShape.SOLID
            || faceShape == FaceShape.MIDDLE_POLE && (blockState.getMaterial() == this.material || block instanceof FenceGateBlock);
    }

    private boolean m_03176864(Block block) {
        return block instanceof ShulkerBoxBlock
            || block instanceof AbstractLeavesBlock
            || block == Blocks.BARRIER
            || block == Blocks.BEACON
            || block == Blocks.CAULDRON
            || block == Blocks.END_GATEWAY
            || block == Blocks.GLASS
            || block == Blocks.GLOWSTONE
            || block == Blocks.ICE
            || block == Blocks.PISTON
            || block == Blocks.STICKY_PISTON
            || block == Blocks.PISTON_HEAD
            || block == Blocks.SEA_LANTERN
            || block == Blocks.STAINED_GLASS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return true;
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
        if (!world.isClient) {
            return LeadItem.attachLead(playerEntity, world, blockPos);
        }

        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        return itemStack.getItem() == Items.LEAD || itemStack.isEmpty();
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return 0;
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return blockState.set(NORTH, this.shouldConnectTo(worldView, blockPos.north(), Direction.SOUTH))
            .set(EAST, this.shouldConnectTo(worldView, blockPos.east(), Direction.WEST))
            .set(SOUTH, this.shouldConnectTo(worldView, blockPos.south(), Direction.NORTH))
            .set(WEST, this.shouldConnectTo(worldView, blockPos.west(), Direction.EAST));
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
        return direction != Direction.UP && direction != Direction.DOWN ? FaceShape.MIDDLE_POLE : FaceShape.CENTER;
    }
}

