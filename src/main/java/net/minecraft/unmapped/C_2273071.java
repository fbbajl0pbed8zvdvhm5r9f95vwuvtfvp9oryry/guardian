package net.minecraft.unmapped;

import javax.annotation.Nullable;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;

public interface C_2273071 {
    C_2273071 f_4186258 = new C_5658148(false, -Double.MAX_VALUE);

    static C_2273071 m_3265165() {
        return f_4186258;
    }

    static C_2273071 m_5299361(@Nullable Entity entity) {
        return entity == null ? m_3265165() : new C_5658148(entity);
    }

    boolean m_7993388();

    boolean m_1740452(VoxelShape voxelShape, BlockPos blockPos);
}

