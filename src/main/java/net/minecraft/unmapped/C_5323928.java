package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class C_5323928 extends DataFix {
    public C_5323928(int i) {
        super(i);
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        return C_2770879.m_5749289(nbtCompound);
    }
}

