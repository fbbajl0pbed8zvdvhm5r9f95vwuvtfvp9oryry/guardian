package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class C_66595058 extends DataFix {
    public C_66595058(int i) {
        super(i);
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        return C_80754635.m_11299400(nbtCompound);
    }
}

