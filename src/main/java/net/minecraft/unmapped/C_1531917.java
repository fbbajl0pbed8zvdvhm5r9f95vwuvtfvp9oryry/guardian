package net.minecraft.unmapped;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.SectionPos;

public interface C_1531917 {
    default void m_2127599(BlockPos blockPos, boolean bl) {
        this.m_3567210(SectionPos.of(blockPos), bl);
    }

    void m_3567210(SectionPos sectionPos, boolean bl);
}

