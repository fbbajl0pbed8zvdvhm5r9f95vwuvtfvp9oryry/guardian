package net.minecraft.unmapped;

public abstract class C_6128795 extends C_2182729 {
    private final String f_1576206;
    private final String f_4776114;
    private final C_3580359.C_4939535 f_4014150;

    public C_6128795(C_2367458 c_2367458, boolean bl, String string, C_3580359.C_4939535 c_4939535, String string2) {
        super(c_2367458, bl);
        this.f_1576206 = string;
        this.f_4014150 = c_4939535;
        this.f_4776114 = string2;
    }

    @Override
    public C_6383824 m_2569017() {
        C_4742812<?> c_4742812 = C_3580359.m_0989858(this.f_4776114, this.m_6724949().m_6278252(this.f_4014150, this.f_4776114));
        return this.m_0921830(
            this.f_1576206,
            this.m_6724949().m_2073957(this.f_4014150),
            this.m_5723448().m_2073957(this.f_4014150),
            c_2062529 -> c_2062529.m_3081775(c_4742812, this.m_5723448().m_6278252(this.f_4014150, this.f_4776114), this::m_1233574)
        );
    }

    protected abstract C_2062529<?> m_1233574(C_2062529<?> c_2062529);
}

