package net.minecraft.block;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.item.Item;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class AttachedPlantStem extends PlantBlock {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    private final GrowableBlock plant;
    private static final Map<Direction, VoxelShape> SHAPES = Maps.newEnumMap(
        ImmutableMap.of(
            Direction.SOUTH,
            VoxelShapes.block(0.375, 0.0, 0.375, 0.625, 0.625, 1.0),
            Direction.WEST,
            VoxelShapes.block(0.0, 0.0, 0.375, 0.625, 0.625, 0.625),
            Direction.NORTH,
            VoxelShapes.block(0.375, 0.0, 0.0, 0.625, 0.625, 0.625),
            Direction.EAST,
            VoxelShapes.block(0.375, 0.0, 0.375, 1.0, 0.625, 0.625)
        )
    );

    protected AttachedPlantStem(GrowableBlock growableBlock, Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH));
        this.plant = growableBlock;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return SHAPES.get(blockState.get(FACING));
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        return blockState2.getBlock() != this.plant && direction == blockState.get(FACING)
            ? this.plant.getStemBlock().defaultState().set(StemBlock.AGE, 7)
            : super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    protected boolean canBePlacedOn(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return blockState.getBlock() == Blocks.FARMLAND;
    }

    protected Item getSeedItem() {
        if (this.plant == Blocks.PUMPKIN) {
            return Items.PUMPKIN_SEEDS;
        } else {
            return this.plant == Blocks.MELON_BLOCK ? Items.MELON_SEEDS : Items.AIR;
        }
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Items.AIR;
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(this.getSeedItem());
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
        return new StateDefinition(this, FACING);
    }
}

