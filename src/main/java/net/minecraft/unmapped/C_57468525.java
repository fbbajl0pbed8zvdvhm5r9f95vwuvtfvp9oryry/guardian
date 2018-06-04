package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;

public abstract class C_57468525 extends C_41040413 {
    public C_57468525(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    protected C_16692459<String, C_32811432<?>> m_77350499(String string, C_32811432<?> c_32811432) {
        NbtCompound nbtCompound = c_32811432.m_44889027(C_17592268.m_72489512());
        String string2 = this.m_24876418(string, nbtCompound);
        return C_16692459.m_80240729(string2, c_32811432.m_57521111(C_17592268.m_72489512(), nbtCompound));
    }

    protected abstract String m_24876418(String string, NbtCompound nbtCompound);
}

