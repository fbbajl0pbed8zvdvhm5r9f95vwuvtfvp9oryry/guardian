package net.minecraft.unmapped;

public abstract class C_1743393 extends C_2182729 {
    public C_1743393(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_9100291.C_1267420<String> c_1267420 = (C_9100291.C_1267420<String>)this.m_6724949().m_9798566(C_3580359.f_1648932);
        C_9100291.C_1267420<String> c_12674202 = (C_9100291.C_1267420<String>)this.m_5723448().m_9798566(C_3580359.f_1648932);
        return this.m_8592687(this.m_3451345(), c_1267420, c_12674202, c_8785082 -> c_3327223 -> {
            String string = c_3327223.m_1278000();
            C_9475358<?> c_9475358 = c_1267420.m_9153264().get(string);
            C_3327223<String, C_2062529<?>> c_33272232 = this.m_7154868(string, this.m_2642680(c_3327223.m_2074969(), c_8785082, c_9475358));
            C_9475358<?> c_94753582 = c_12674202.m_9153264().get(c_33272232.m_1278000());
            if (!c_94753582.m_4705506(c_33272232.m_2074969().m_0644306(), true)) {
                throw new IllegalStateException(String.format("Dynamic type check failed: %s not equal to %s", c_94753582, c_33272232.m_2074969().m_0644306()));
            } else {
                return C_3327223.m_4516495(c_33272232.m_1278000(), c_33272232.m_2074969().m_1371192());
            }
        });
    }

    private <A> C_2062529<A> m_2642680(Object object, C_8785082<?> c_8785082, C_9475358<A> c_9475358) {
        return new C_2062529<>(c_9475358, c_8785082, (A)object);
    }

    protected abstract String m_3451345();

    protected abstract C_3327223<String, C_2062529<?>> m_7154868(String string, C_2062529<?> c_2062529);
}

