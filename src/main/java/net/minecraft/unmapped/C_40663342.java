package net.minecraft.unmapped;

public class C_40663342 extends C_44893374 {
    public C_40663342(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl, "BlockEntityKeepPacked", C_17592268.f_52617100, "DUMMY");
    }

    private static C_22499196<?> m_88325299(C_22499196<?> c_22499196) {
        return c_22499196.m_19569765("keepPacked", c_22499196.m_41356851(true));
    }

    @Override
    protected C_32811432<?> m_25970257(C_32811432<?> c_32811432) {
        return c_32811432.m_21880976(C_17592268.m_72489512(), C_40663342::m_88325299);
    }
}

