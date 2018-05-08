package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;

public class C_5420043 extends C_6128795 {
    public C_5420043(int i, boolean bl) {
        super(i, bl, "EntityWolfColorFix", C_3580359.f_1648932, "minecraft:wolf");
    }

    public NbtCompound m_4092322(NbtCompound nbtCompound) {
        if (nbtCompound.contains("CollarColor", 99)) {
            nbtCompound.putByte("CollarColor", (byte)(15 - nbtCompound.getInt("CollarColor")));
        }

        return nbtCompound;
    }

    @Override
    protected C_2062529<?> m_1233574(C_2062529<?> c_2062529) {
        C_4742812<NbtCompound> c_4742812 = C_3580359.m_3300846().m_5629522();
        return c_2062529.m_1112527(c_4742812, this.m_4092322(c_2062529.m_9099615(c_4742812)));
    }
}

