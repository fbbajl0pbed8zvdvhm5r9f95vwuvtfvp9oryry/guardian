package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public final class C_85689233 implements Comparable<C_85689233> {
    public final double f_72924365;
    public final double f_35958236;
    public final long f_89995822;
    public final String f_40174212;

    public C_85689233(String string, double d, double e, long l) {
        this.f_40174212 = string;
        this.f_72924365 = d;
        this.f_35958236 = e;
        this.f_89995822 = l;
    }

    public int compareTo(C_85689233 c_85689233) {
        if (c_85689233.f_72924365 < this.f_72924365) {
            return -1;
        } else {
            return c_85689233.f_72924365 > this.f_72924365 ? 1 : c_85689233.f_40174212.compareTo(this.f_40174212);
        }
    }

    @Environment(EnvType.CLIENT)
    public int m_63772912() {
        return (this.f_40174212.hashCode() & 11184810) + 4473924;
    }
}

