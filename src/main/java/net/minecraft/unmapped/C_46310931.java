package net.minecraft.unmapped;

import net.minecraft.block.shape.VoxelShape;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class C_46310931 implements C_76113457 {
    private final boolean f_44757416;
    private final double f_78190950;

    protected C_46310931(boolean bl, double d) {
        this.f_44757416 = bl;
        this.f_78190950 = d;
    }

    public C_46310931(Entity entity) {
        this(entity.isSneaking(), entity.getShape().minY);
    }

    @Override
    public boolean m_88543284() {
        return this.f_44757416;
    }

    @Override
    public boolean m_99764769(VoxelShape voxelShape, BlockPos blockPos) {
        return this.f_78190950 > blockPos.getY() + voxelShape.max(Direction.Axis.Y) - 1.0E-5F;
    }
}

