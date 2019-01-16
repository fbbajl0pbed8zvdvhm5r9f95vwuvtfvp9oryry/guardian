package net.minecraft.unmapped;

import net.minecraft.block.shape.VoxelShape;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;

public interface C_76113457 {
    static C_76113457 m_79502571() {
        return C_46310931.f_40910103;
    }

    static C_76113457 m_90894710(Entity entity) {
        return new C_46310931(entity);
    }

    boolean m_88543284();

    boolean m_99764769(VoxelShape voxelShape, BlockPos blockPos, boolean bl);

    boolean m_55214857(Item item);
}

