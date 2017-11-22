package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class WallSkullBlock extends SkullBlock {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    protected static final VoxelShape f_74655062 = VoxelShapes.block(0.25, 0.25, 0.5, 0.75, 0.75, 1.0);
    protected static final VoxelShape f_93936718 = VoxelShapes.block(0.25, 0.25, 0.0, 0.75, 0.75, 0.5);
    protected static final VoxelShape f_14021435 = VoxelShapes.block(0.5, 0.25, 0.25, 1.0, 0.75, 0.75);
    protected static final VoxelShape f_15793188 = VoxelShapes.block(0.0, 0.25, 0.25, 0.5, 0.75, 0.75);
    private static final Map<Direction, VoxelShape> SHAPES = Maps.newEnumMap(Direction.class);

    protected WallSkullBlock(FloorSkullBlock.Type type) {
        super(type);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH));
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPES.get(blockState.get(FACING));
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockState blockState = this.defaultState();
        World world = blockPlaceContext.getWorld();
        BlockPos blockPos = blockPlaceContext.getPos();
        Direction[] directions = blockPlaceContext.getNearestLookingDirections();

        for (Direction direction : directions) {
            if (direction.getAxis().isHorizontal()) {
                Direction direction2 = direction.getOpposite();
                blockState = blockState.set(FACING, direction2);
                if (!world.getBlockState(blockPos.offset(direction)).canBeReplaced(blockPlaceContext)) {
                    return blockState;
                }
            }
        }

        return null;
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
        SHAPES.put(Direction.NORTH, f_74655062);
        SHAPES.put(Direction.SOUTH, f_93936718);
        SHAPES.put(Direction.EAST, f_15793188);
        SHAPES.put(Direction.WEST, f_14021435);
    }
}

