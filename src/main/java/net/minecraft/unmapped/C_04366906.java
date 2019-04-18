package net.minecraft.unmapped;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;

public class C_04366906 {
    public final int f_11982426;
    public final int f_80479636;

    public C_04366906(int i, int j) {
        this.f_11982426 = i;
        this.f_80479636 = j;
    }

    public C_04366906(BlockPos blockPos) {
        this.f_11982426 = blockPos.getX();
        this.f_80479636 = blockPos.getZ();
    }

    public ChunkPos m_82403038() {
        return new ChunkPos(this.f_11982426 >> 4, this.f_80479636 >> 4);
    }

    public long m_79355245() {
        return m_81144898(this.f_11982426, this.f_80479636);
    }

    public static long m_81144898(int i, int j) {
        return i & 4294967295L | (j & 4294967295L) << 32;
    }

    @Override
    public String toString() {
        return "[" + this.f_11982426 + ", " + this.f_80479636 + "]";
    }

    @Override
    public int hashCode() {
        int i = 1664525 * this.f_11982426 + 1013904223;
        int j = 1664525 * (this.f_80479636 ^ -559038737) + 1013904223;
        return i ^ j;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof C_04366906)) {
            return false;
        }

        C_04366906 c_04366906 = (C_04366906)object;
        return this.f_11982426 == c_04366906.f_11982426 && this.f_80479636 == c_04366906.f_80479636;
    }
}

