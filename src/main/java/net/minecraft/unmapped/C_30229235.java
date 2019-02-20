package net.minecraft.unmapped;

import javax.annotation.Nullable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.SectionPos;
import net.minecraft.world.chunk.ChunkNibbleStorage;

public interface C_30229235 extends C_41719563 {
    @Nullable
    ChunkNibbleStorage m_51678358(SectionPos sectionPos);

    int m_01234367(BlockPos blockPos);

    enum C_51991533 implements C_30229235 {
        INSTANCE;

        @Nullable
        @Override
        public ChunkNibbleStorage m_51678358(SectionPos sectionPos) {
            return null;
        }

        @Override
        public int m_01234367(BlockPos blockPos) {
            return 0;
        }

        @Override
        public void m_45169760(SectionPos sectionPos, boolean bl) {
        }
    }
}

