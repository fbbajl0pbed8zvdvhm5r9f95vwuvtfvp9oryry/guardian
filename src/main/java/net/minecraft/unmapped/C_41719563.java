package net.minecraft.unmapped;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.SectionPos;

public interface C_41719563 {
    default void m_66981175(BlockPos blockPos, boolean bl) {
        this.m_45169760(SectionPos.of(blockPos), bl);
    }

    void m_45169760(SectionPos sectionPos, boolean bl);
}

