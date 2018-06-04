package net.minecraft.unmapped;

public class C_40663342 extends C_44893374 {
    public C_40663342(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl, "BlockEntityKeepPacked", C_17592268.f_52617100, "DUMMY");
    }

    @Override
    protected C_32811432<?> m_25970257(C_32811432<?> c_32811432) {
        return c_32811432.m_21880976(C_17592268.m_72489512(), nbtCompound -> {
            nbtCompound.putBoolean("keepPacked", true);
            return nbtCompound;
        });
    }
}

