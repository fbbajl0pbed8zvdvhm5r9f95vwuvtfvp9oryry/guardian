package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class AttachedPlantStem extends PlantBlock {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    private final GrowableBlock plant;
    private static final Map<Direction, VoxelShape> SHAPES = Maps.newEnumMap(Direction.class);

    protected AttachedPlantStem(GrowableBlock growableBlock) {
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH));
        this.plant = growableBlock;
        this.setCreativeModeTab(null);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPES.get(blockState.get(FACING));
    }

    @Override
    public void dropItems(BlockState blockState, World world, BlockPos blockPos, float f, int i) {
        super.dropItems(blockState, world, blockPos, f, i);
        if (!world.isClient) {
            Item item = this.getSeedItem();
            if (item != Items.AIR) {
                for (int j = 0; j < 3; j++) {
                    if (!(world.random.nextFloat() > 0.46666667F)) {
                        dropItem(world, blockPos, new ItemStack(item));
                    }
                }
            }
        }
    }

    @Override
    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, World world, BlockPos blockPos, BlockPos blockPos2) {
        return blockState2.getBlock() != this.plant && direction == blockState.get(FACING)
            ? this.plant.getStemBlock().defaultState().set(StemBlock.AGE, 7)
            : super.updateShape(blockState, direction, blockState2, world, blockPos, blockPos2);
    }

    protected Item getSeedItem() {
        if (this.plant == Blocks.PUMPKIN) {
            return Items.PUMPKIN_SEEDS;
        } else {
            return this.plant == Blocks.MELON_BLOCK ? Items.MELON_SEEDS : Items.AIR;
        }
    }

    @Override
    public Item getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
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

    static {
        SHAPES.put(Direction.SOUTH, VoxelShapes.block(0.375, 0.0, 0.375, 0.625, 0.625, 1.0));
        SHAPES.put(Direction.WEST, VoxelShapes.block(0.0, 0.0, 0.375, 0.625, 0.625, 0.625));
        SHAPES.put(Direction.NORTH, VoxelShapes.block(0.375, 0.0, 0.0, 0.625, 0.625, 0.625));
        SHAPES.put(Direction.EAST, VoxelShapes.block(0.375, 0.0, 0.375, 1.0, 0.625, 0.625));
    }
}

