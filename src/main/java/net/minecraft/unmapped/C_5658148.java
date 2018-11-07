package net.minecraft.unmapped;

import net.minecraft.block.shape.VoxelShape;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class C_5658148 implements C_2273071 {
    private final boolean f_2762248;
    private final double f_7908562;

    protected C_5658148(boolean bl, double d) {
        this.f_2762248 = bl;
        this.f_7908562 = d;
    }

    public C_5658148(Entity entity) {
        this(entity.isSneaking(), entity.getShape().minY);
    }

    @Override
    public boolean m_7993388() {
        return this.f_2762248;
    }

    @Override
    public boolean m_1740452(VoxelShape voxelShape, BlockPos blockPos) {
        return this.f_7908562 > blockPos.getY() + voxelShape.max(Direction.Axis.Y) - 1.0E-5F;
    }
}

