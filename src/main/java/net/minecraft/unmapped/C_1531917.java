package net.minecraft.unmapped;

import net.minecraft.util.math.BlockPos;

public interface C_1531917 {
    default void m_2127599(BlockPos blockPos, boolean bl) {
        this.m_3567210(blockPos.getX() >> 4, blockPos.getY() >> 4, blockPos.getZ() >> 4, bl);
    }

    void m_3567210(int i, int j, int k, boolean bl);
}

