package net.minecraft.unmapped;

import net.minecraft.util.math.BlockPos;

public interface C_41719563 {
    default void m_66981175(BlockPos blockPos, boolean bl) {
        this.m_45169760(blockPos.getX() >> 4, blockPos.getY() >> 4, blockPos.getZ() >> 4, bl);
    }

    void m_45169760(int i, int j, int k, boolean bl);
}

