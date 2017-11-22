package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class MushroomBlock extends Block {
    public static final BooleanProperty NORTH = BooleanProperty.of("north");
    public static final BooleanProperty EAST = BooleanProperty.of("east");
    public static final BooleanProperty SOUTH = BooleanProperty.of("south");
    public static final BooleanProperty WEST = BooleanProperty.of("west");
    public static final BooleanProperty UP = BooleanProperty.of("up");
    public static final BooleanProperty DOWN = BooleanProperty.of("down");
    private static final Map<Direction, BooleanProperty> PROPERTIES_BY_DIRECTION = Maps.newEnumMap(Direction.class);
    @Nullable
    private final Block plant;

    public MushroomBlock(Material material, MapColor mapColor, @Nullable Block block) {
        super(material, mapColor);
        this.plant = block;
        this.setDefaultState(this.stateDefinition.any().set(NORTH, true).set(EAST, true).set(SOUTH, true).set(WEST, true).set(UP, true).set(DOWN, true));
    }

    @Override
    public int getBaseDropCount(BlockState blockState, Random random) {
        return Math.max(0, random.nextInt(9) - 6);
    }

    @Override
    public Item getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return this.plant == null ? Items.AIR : Item.byBlock(this.plant);
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        World world = blockPlaceContext.getWorld();
        BlockPos blockPos = blockPlaceContext.getPos();
        return this.defaultState()
            .set(DOWN, this != world.getBlockState(blockPos.down()).getBlock())
            .set(UP, this != world.getBlockState(blockPos.up()).getBlock())
            .set(NORTH, this != world.getBlockState(blockPos.north()).getBlock())
            .set(EAST, this != world.getBlockState(blockPos.east()).getBlock())
            .set(SOUTH, this != world.getBlockState(blockPos.south()).getBlock())
            .set(WEST, this != world.getBlockState(blockPos.west()).getBlock());
    }

    @Override
    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, World world, BlockPos blockPos, BlockPos blockPos2) {
        return blockState2.getBlock() == this ? blockState.set(PROPERTIES_BY_DIRECTION.get(direction), false) : blockState;
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(PROPERTIES_BY_DIRECTION.get(blockRotation.apply(Direction.NORTH)), blockState.get(NORTH))
            .set(PROPERTIES_BY_DIRECTION.get(blockRotation.apply(Direction.SOUTH)), blockState.get(SOUTH))
            .set(PROPERTIES_BY_DIRECTION.get(blockRotation.apply(Direction.EAST)), blockState.get(EAST))
            .set(PROPERTIES_BY_DIRECTION.get(blockRotation.apply(Direction.WEST)), blockState.get(WEST))
            .set(PROPERTIES_BY_DIRECTION.get(blockRotation.apply(Direction.UP)), blockState.get(UP))
            .set(PROPERTIES_BY_DIRECTION.get(blockRotation.apply(Direction.DOWN)), blockState.get(DOWN));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState.set(PROPERTIES_BY_DIRECTION.get(blockMirror.apply(Direction.NORTH)), blockState.get(NORTH))
            .set(PROPERTIES_BY_DIRECTION.get(blockMirror.apply(Direction.SOUTH)), blockState.get(SOUTH))
            .set(PROPERTIES_BY_DIRECTION.get(blockMirror.apply(Direction.EAST)), blockState.get(EAST))
            .set(PROPERTIES_BY_DIRECTION.get(blockMirror.apply(Direction.WEST)), blockState.get(WEST))
            .set(PROPERTIES_BY_DIRECTION.get(blockMirror.apply(Direction.UP)), blockState.get(UP))
            .set(PROPERTIES_BY_DIRECTION.get(blockMirror.apply(Direction.DOWN)), blockState.get(DOWN));
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, UP, DOWN, NORTH, EAST, SOUTH, WEST);
    }

    static {
        PROPERTIES_BY_DIRECTION.put(Direction.NORTH, NORTH);
        PROPERTIES_BY_DIRECTION.put(Direction.EAST, EAST);
        PROPERTIES_BY_DIRECTION.put(Direction.SOUTH, SOUTH);
        PROPERTIES_BY_DIRECTION.put(Direction.WEST, WEST);
        PROPERTIES_BY_DIRECTION.put(Direction.UP, UP);
        PROPERTIES_BY_DIRECTION.put(Direction.DOWN, DOWN);
    }
}

