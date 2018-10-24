package net.minecraft.unmapped;

import javax.annotation.Nullable;
import net.minecraft.util.math.BlockPos;

public interface C_9768178 extends C_1531917 {
    @Nullable
    byte[] m_6899586(int i, int j, int k);

    int m_7382250(BlockPos blockPos);

    enum C_0660484 implements C_9768178 {
        f_8758563;

        @Nullable
        @Override
        public byte[] m_6899586(int i, int j, int k) {
            return null;
        }

        @Override
        public int m_7382250(BlockPos blockPos) {
            return 0;
        }

        @Override
        public void m_3567210(int i, int j, int k, boolean bl) {
        }
    }
}

