package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;

public class C_5420043 extends C_6128795 {
    public C_5420043(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl, "EntityWolfColorFix", C_3580359.f_1648932, "minecraft:wolf");
    }

    public NbtCompound m_4092322(NbtCompound nbtCompound) {
        if (nbtCompound.contains("CollarColor", 99)) {
            nbtCompound.putByte("CollarColor", (byte)(15 - nbtCompound.getInt("CollarColor")));
        }

        return nbtCompound;
    }

    @Override
    protected C_2062529<?> m_1233574(C_2062529<?> c_2062529) {
        return c_2062529.m_9613191(C_3580359.m_4619061(), this::m_4092322);
    }
}

