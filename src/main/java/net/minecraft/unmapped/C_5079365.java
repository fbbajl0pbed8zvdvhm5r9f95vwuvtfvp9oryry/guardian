package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;

public abstract class C_5079365 extends C_1743393 {
    public C_5079365(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    protected C_3327223<String, C_2062529<?>> m_7154868(String string, C_2062529<?> c_2062529) {
        NbtCompound nbtCompound = c_2062529.m_9891260(C_3580359.m_4619061());
        String string2 = this.m_1505701(string, nbtCompound);
        return C_3327223.m_4516495(string2, c_2062529.m_1112527(C_3580359.m_4619061(), nbtCompound));
    }

    protected abstract String m_1505701(String string, NbtCompound nbtCompound);
}

