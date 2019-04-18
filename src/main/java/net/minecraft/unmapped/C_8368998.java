package net.minecraft.unmapped;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;

public class C_8368998 {
    public final int f_6916930;
    public final int f_4232363;

    public C_8368998(int i, int j) {
        this.f_6916930 = i;
        this.f_4232363 = j;
    }

    public C_8368998(BlockPos blockPos) {
        this.f_6916930 = blockPos.getX();
        this.f_4232363 = blockPos.getZ();
    }

    public ChunkPos m_2183673() {
        return new ChunkPos(this.f_6916930 >> 4, this.f_4232363 >> 4);
    }

    public long m_3849084() {
        return m_7616233(this.f_6916930, this.f_4232363);
    }

    public static long m_7616233(int i, int j) {
        return i & 4294967295L | (j & 4294967295L) << 32;
    }

    @Override
    public String toString() {
        return "[" + this.f_6916930 + ", " + this.f_4232363 + "]";
    }

    @Override
    public int hashCode() {
        int i = 1664525 * this.f_6916930 + 1013904223;
        int j = 1664525 * (this.f_4232363 ^ -559038737) + 1013904223;
        return i ^ j;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof C_8368998)) {
            return false;
        }

        C_8368998 c_8368998 = (C_8368998)object;
        return this.f_6916930 == c_8368998.f_6916930 && this.f_4232363 == c_8368998.f_4232363;
    }
}

