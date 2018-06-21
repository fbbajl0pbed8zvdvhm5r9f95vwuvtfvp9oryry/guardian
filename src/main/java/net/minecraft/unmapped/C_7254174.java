package net.minecraft.unmapped;

public class C_7254174 extends C_6128795 {
    public C_7254174(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl, "BlockEntityKeepPacked", C_3580359.f_2715054, "DUMMY");
    }

    private static C_8215692<?> m_3548234(C_8215692<?> c_8215692) {
        return c_8215692.m_8354728("keepPacked", c_8215692.m_9505200(true));
    }

    @Override
    protected C_2062529<?> m_1233574(C_2062529<?> c_2062529) {
        return c_2062529.m_9613191(C_3580359.m_4619061(), C_7254174::m_3548234);
    }
}

