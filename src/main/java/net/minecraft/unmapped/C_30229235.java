package net.minecraft.unmapped;

import javax.annotation.Nullable;
import net.minecraft.util.math.BlockPos;

public interface C_30229235 extends C_41719563 {
    @Nullable
    byte[] m_51678358(int i, int j, int k);

    int m_01234367(BlockPos blockPos);

    enum C_51991533 implements C_30229235 {
        INSTANCE;

        @Nullable
        @Override
        public byte[] m_51678358(int i, int j, int k) {
            return null;
        }

        @Override
        public int m_01234367(BlockPos blockPos) {
            return 0;
        }

        @Override
        public void m_45169760(int i, int j, int k, boolean bl) {
        }
    }
}

