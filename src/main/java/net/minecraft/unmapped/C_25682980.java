package net.minecraft.unmapped;

public class C_25682980 extends C_44893374 {
    public C_25682980(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl, "Colorless shulker entity fix", C_17592268.f_06849254, "minecraft:shulker");
    }

    @Override
    protected C_32811432<?> m_25970257(C_32811432<?> c_32811432) {
        return c_32811432.m_21880976(
            C_17592268.m_72489512(),
            c_22499196 -> c_22499196.m_47825650("Color") == 10 ? c_22499196.m_19569765("Color", c_22499196.m_39078229((byte)16)) : c_22499196
        );
    }
}

