package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public final class C_0774272 implements Comparable<C_0774272> {
    public final double f_6759627;
    public final double f_2705015;
    public final long f_2628840;
    public final String f_5852321;

    public C_0774272(String string, double d, double e, long l) {
        this.f_5852321 = string;
        this.f_6759627 = d;
        this.f_2705015 = e;
        this.f_2628840 = l;
    }

    public int compareTo(C_0774272 c_0774272) {
        if (c_0774272.f_6759627 < this.f_6759627) {
            return -1;
        } else {
            return c_0774272.f_6759627 > this.f_6759627 ? 1 : c_0774272.f_5852321.compareTo(this.f_5852321);
        }
    }

    @Environment(EnvType.CLIENT)
    public int m_5089971() {
        return (this.f_5852321.hashCode() & 11184810) + 4473924;
    }
}

