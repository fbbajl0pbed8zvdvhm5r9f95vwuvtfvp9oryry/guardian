package net.minecraft.unmapped;

public abstract class C_5079365 extends C_1743393 {
    public C_5079365(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    protected C_3327223<String, C_2062529<?>> m_7154868(String string, C_2062529<?> c_2062529) {
        C_8215692<?> c_8215692 = c_2062529.m_9891260(C_3580359.m_4619061());
        C_3327223<String, C_8215692<?>> c_3327223 = this.m_1505701(string, c_8215692);
        return C_3327223.m_4516495(c_3327223.m_1278000(), c_2062529.m_1112527(C_3580359.m_4619061(), c_3327223.m_2074969()));
    }

    protected abstract C_3327223<String, C_8215692<?>> m_1505701(String string, C_8215692<?> c_8215692);
}

