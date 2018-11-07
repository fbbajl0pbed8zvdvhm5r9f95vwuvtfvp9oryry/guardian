package net.minecraft.unmapped;

import javax.annotation.Nullable;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;

public interface C_76113457 {
    C_76113457 f_51367066 = new C_46310931(false, -Double.MAX_VALUE);

    static C_76113457 m_79502571() {
        return f_51367066;
    }

    static C_76113457 m_90894710(@Nullable Entity entity) {
        return entity == null ? m_79502571() : new C_46310931(entity);
    }

    boolean m_88543284();

    boolean m_99764769(VoxelShape voxelShape, BlockPos blockPos);
}

