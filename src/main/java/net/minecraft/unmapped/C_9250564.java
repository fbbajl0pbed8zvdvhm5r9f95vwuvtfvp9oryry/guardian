package net.minecraft.unmapped;

public class C_9250564 extends C_6128795 {
    public C_9250564(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl, "Colorless shulker entity fix", C_3580359.f_1648932, "minecraft:shulker");
    }

    @Override
    protected C_2062529<?> m_1233574(C_2062529<?> c_2062529) {
        return c_2062529.m_9613191(
            C_3580359.m_4619061(), c_8215692 -> c_8215692.m_2926390("Color") == 10 ? c_8215692.m_8354728("Color", c_8215692.m_5470005((byte)16)) : c_8215692
        );
    }
}

