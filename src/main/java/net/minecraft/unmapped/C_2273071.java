package net.minecraft.unmapped;

import net.minecraft.block.shape.VoxelShape;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;

public interface C_2273071 {
    static C_2273071 m_3265165() {
        return C_5658148.f_1913510;
    }

    static C_2273071 m_5299361(Entity entity) {
        return new C_5658148(entity);
    }

    boolean m_7993388();

    boolean m_1740452(VoxelShape voxelShape, BlockPos blockPos, boolean bl);

    boolean m_0507565(Item item);
}

