package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldView;

public class PaneBlock extends Block {
    public static final BooleanProperty NORTH = BooleanProperty.of("north");
    public static final BooleanProperty EAST = BooleanProperty.of("east");
    public static final BooleanProperty SOUTH = BooleanProperty.of("south");
    public static final BooleanProperty WEST = BooleanProperty.of("west");
    protected static final Map<Direction, BooleanProperty> PROPERTIES_BY_DIRECTION = Maps.newEnumMap(Direction.class);
    protected final VoxelShape[] shapes;
    protected final VoxelShape[] collisionShapes;

    protected PaneBlock(Material material, float f, float g, float h, float i, float j) {
        this(material, material.getColor(), f, g, h, i, j);
    }

    protected PaneBlock(Material material, MapColor mapColor, float f, float g, float h, float i, float j) {
        super(material, mapColor);
        this.shapes = this.makeShapes(f, g, j, j);
        this.collisionShapes = this.makeShapes(f, g, h, i);
    }

    protected VoxelShape[] makeShapes(float f, float g, float h, float i) {
        float j = 0.5F - f;
        float k = 0.5F + f;
        float l = 0.5F - g;
        float m = 0.5F + g;
        VoxelShape voxelShape = VoxelShapes.block(j, 0.0, j, k, h, k);
        VoxelShape voxelShape2 = VoxelShapes.block(l, 0.0, 0.0, m, i, m);
        VoxelShape voxelShape3 = VoxelShapes.block(l, 0.0, l, m, i, 1.0);
        VoxelShape voxelShape4 = VoxelShapes.block(0.0, 0.0, l, m, i, m);
        VoxelShape voxelShape5 = VoxelShapes.block(l, 0.0, l, 1.0, i, m);
        VoxelShape voxelShape6 = VoxelShapes.or(voxelShape2, voxelShape5);
        VoxelShape voxelShape7 = VoxelShapes.or(voxelShape3, voxelShape4);
        VoxelShape[] voxelShapes = new VoxelShape[]{
            VoxelShapes.empty(),
            voxelShape3,
            voxelShape4,
            voxelShape7,
            voxelShape2,
            VoxelShapes.or(voxelShape3, voxelShape2),
            VoxelShapes.or(voxelShape4, voxelShape2),
            VoxelShapes.or(voxelShape7, voxelShape2),
            voxelShape5,
            VoxelShapes.or(voxelShape3, voxelShape5),
            VoxelShapes.or(voxelShape4, voxelShape5),
            VoxelShapes.or(voxelShape7, voxelShape5),
            voxelShape6,
            VoxelShapes.or(voxelShape3, voxelShape6),
            VoxelShapes.or(voxelShape4, voxelShape6),
            VoxelShapes.or(voxelShape7, voxelShape6)
        };

        for (int n = 0; n < 16; n++) {
            voxelShapes[n] = VoxelShapes.or(voxelShape, voxelShapes[n]);
        }

        return voxelShapes;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return this.collisionShapes[this.getShapeIndex(blockState)];
    }

    @Override
    public VoxelShape getCollisionShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return this.shapes[this.getShapeIndex(blockState)];
    }

    private static int getShapeIndex(Direction direction) {
        return 1 << direction.getIdHorizontal();
    }

    protected int getShapeIndex(BlockState blockState) {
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

    static {
        PROPERTIES_BY_DIRECTION.put(Direction.NORTH, NORTH);
        PROPERTIES_BY_DIRECTION.put(Direction.EAST, EAST);
        PROPERTIES_BY_DIRECTION.put(Direction.SOUTH, SOUTH);
        PROPERTIES_BY_DIRECTION.put(Direction.WEST, WEST);
    }
}

