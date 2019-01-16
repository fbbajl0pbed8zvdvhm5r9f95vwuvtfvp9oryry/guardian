package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;

public class PipeBlock extends Block {
    private static final Direction[] DIRECTIONS = Direction.values();
    public static final BooleanProperty NORTH = net.minecraft.state.property.Properties.NORTH;
    public static final BooleanProperty EAST = net.minecraft.state.property.Properties.EAST;
    public static final BooleanProperty SOUTH = net.minecraft.state.property.Properties.SOUTH;
    public static final BooleanProperty WEST = net.minecraft.state.property.Properties.WEST;
    public static final BooleanProperty UP = net.minecraft.state.property.Properties.UP;
    public static final BooleanProperty DOWN = net.minecraft.state.property.Properties.DOWN;
    public static final Map<Direction, BooleanProperty> PROPERTIES_BY_DIRECTION = Utils.make(Maps.newEnumMap(Direction.class), enumMap -> {
        enumMap.put(Direction.NORTH, NORTH);
        enumMap.put(Direction.EAST, EAST);
        enumMap.put(Direction.SOUTH, SOUTH);
        enumMap.put(Direction.WEST, WEST);
        enumMap.put(Direction.UP, UP);
        enumMap.put(Direction.DOWN, DOWN);
    });
    protected final VoxelShape[] shapes;

    protected PipeBlock(float f, Block.Properties properties) {
        super(properties);
        this.shapes = this.makeShapes(f);
    }

    private VoxelShape[] makeShapes(float f) {
        float g = 0.5F - f;
        float h = 0.5F + f;
        VoxelShape voxelShape = Block.block(g * 16.0F, g * 16.0F, g * 16.0F, h * 16.0F, h * 16.0F, h * 16.0F);
        VoxelShape[] voxelShapes = new VoxelShape[DIRECTIONS.length];

        for (int i = 0; i < DIRECTIONS.length; i++) {
            Direction direction = DIRECTIONS[i];
            voxelShapes[i] = VoxelShapes.block(
                0.5 + Math.min(-f, direction.getOffsetX() * 0.5),
                0.5 + Math.min(-f, direction.getOffsetY() * 0.5),
                0.5 + Math.min(-f, direction.getOffsetZ() * 0.5),
                0.5 + Math.max(f, direction.getOffsetX() * 0.5),
                0.5 + Math.max(f, direction.getOffsetY() * 0.5),
                0.5 + Math.max(f, direction.getOffsetZ() * 0.5)
            );
        }

        VoxelShape[] voxelShapes2 = new VoxelShape[64];

        for (int j = 0; j < 64; j++) {
            VoxelShape voxelShape2 = voxelShape;

            for (int k = 0; k < DIRECTIONS.length; k++) {
                if ((j & 1 << k) != 0) {
                    voxelShape2 = VoxelShapes.or(voxelShape2, voxelShapes[k]);
                }
            }

            voxelShapes2[j] = voxelShape2;
        }

        return voxelShapes2;
    }

    @Override
    public boolean propagatesSkyLight(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return false;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        return this.shapes[this.getShapeIndex(blockState)];
    }

    protected int getShapeIndex(BlockState blockState) {
        int i = 0;

        for (int j = 0; j < DIRECTIONS.length; j++) {
            if (blockState.get(PROPERTIES_BY_DIRECTION.get(DIRECTIONS[j]))) {
                i |= 1 << j;
            }
        }

        return i;
    }
}

