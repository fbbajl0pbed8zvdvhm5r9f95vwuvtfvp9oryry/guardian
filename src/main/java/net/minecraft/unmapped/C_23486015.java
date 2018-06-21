package net.minecraft.unmapped;

import net.minecraft.util.Utils;

public class C_23486015 extends C_44893374 {
    public C_23486015(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl, "BlockEntityBannerColorFix", C_17592268.f_52617100, "minecraft:banner");
    }

    public C_22499196<?> m_67329639(C_22499196<?> c_22499196) {
        c_22499196 = c_22499196.m_11142215("Base", c_22499196x -> c_22499196x.m_74323788(15 - c_22499196x.m_88698080(0).intValue()));
        return c_22499196.m_11142215(
            "Patterns",
            c_22499196x -> Utils.m_35906685(
                c_22499196x.m_65668453()
                    .map(
                        stream -> stream.map(
                            c_22499196xx -> c_22499196xx.m_11142215(
                                "Color", c_22499196xxx -> c_22499196xxx.m_74323788(15 - c_22499196xxx.m_88698080(0).intValue())
                            )
                        )
                    )
                    .map(c_22499196x::m_24652055),
                c_22499196x
            )
        );
    }

    @Override
    protected C_32811432<?> m_25970257(C_32811432<?> c_32811432) {
        return c_32811432.m_21880976(C_17592268.m_72489512(), this::m_67329639);
    }
}

