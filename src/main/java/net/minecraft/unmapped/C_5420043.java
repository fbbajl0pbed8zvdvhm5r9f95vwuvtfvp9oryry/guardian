package net.minecraft.unmapped;

public class C_5420043 extends C_6128795 {
    public C_5420043(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl, "EntityWolfColorFix", C_3580359.f_1648932, "minecraft:wolf");
    }

    public C_8215692<?> m_4092322(C_8215692<?> c_8215692) {
        return c_8215692.m_3332863("CollarColor", c_8215692x -> c_8215692x.m_5470005((byte)(15 - c_8215692x.m_2261361(0).intValue())));
    }

    @Override
    protected C_2062529<?> m_1233574(C_2062529<?> c_2062529) {
        return c_2062529.m_9613191(C_3580359.m_4619061(), this::m_4092322);
    }
}

