package net.minecraft.unmapped;

public class C_37872322 extends C_44893374 {
    public C_37872322(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl, "EntityWolfColorFix", C_17592268.f_06849254, "minecraft:wolf");
    }

    public C_22499196<?> m_27539649(C_22499196<?> c_22499196) {
        return c_22499196.m_11142215("CollarColor", c_22499196x -> c_22499196x.m_39078229((byte)(15 - c_22499196x.m_88698080(0).intValue())));
    }

    @Override
    protected C_32811432<?> m_25970257(C_32811432<?> c_32811432) {
        return c_32811432.m_21880976(C_17592268.m_72489512(), this::m_27539649);
    }
}

