package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldView;

public class PipeBlock extends Block {
    private static final Direction[] DIRECTIONS = Direction.values();
    public static final BooleanProperty NORTH = BooleanProperty.of("north");
    public static final BooleanProperty EAST = BooleanProperty.of("east");
    public static final BooleanProperty SOUTH = BooleanProperty.of("south");
    public static final BooleanProperty WEST = BooleanProperty.of("west");
    public static final BooleanProperty UP = BooleanProperty.of("up");
    public static final BooleanProperty DOWN = BooleanProperty.of("down");
    public static final Map<Direction, BooleanProperty> PROPERTIES_BY_DIRECTION = Utils.make(() -> {
        EnumMap<Direction, BooleanProperty> enumMap = Maps.newEnumMap(Direction.class);
        enumMap.put(Direction.NORTH, NORTH);
        enumMap.put(Direction.EAST, EAST);
        enumMap.put(Direction.SOUTH, SOUTH);
        enumMap.put(Direction.WEST, WEST);
        enumMap.put(Direction.UP, UP);
        enumMap.put(Direction.DOWN, DOWN);
        return enumMap;
    });
    protected final VoxelShape[] shapes;

    protected PipeBlock(Material material, MapColor mapColor, float f) {
        super(material, mapColor);
        this.shapes = this.makeShapes(f);
    }

    private VoxelShape[] makeShapes(float f) {
        float g = 0.5F - f;
        float h = 0.5F + f;
        VoxelShape voxelShape = VoxelShapes.block(g, g, g, h, h, h);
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
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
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

