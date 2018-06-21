package net.minecraft.unmapped;

public class C_7347232 extends C_2182729 {
    public C_7347232(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_5723448().m_2073957(C_3580359.f_0114598);
        return this.m_0921830("SavedDataVillageCropFix", this.m_6724949().m_2073957(C_3580359.f_0114598), c_9475358, c_2062529 -> {
            C_8215692<?> c_8215692 = this.m_9828024(c_2062529.m_9099615(C_3580359.m_4619061()));
            return c_9475358.m_6462567(c_8215692).m_2074969().orElseThrow(() -> new IllegalStateException("Could not parse new village data."));
        });
    }

    private C_8215692<?> m_9828024(C_8215692<?> c_8215692) {
        c_8215692.m_4434135("Children").flatMap(C_8215692::m_3199031).map(stream -> stream.map(c_8215692x -> {
            String string = c_8215692x.m_6577351("id");
            if ("ViF".equals(string)) {
                c_8215692x = m_8868969(c_8215692x, "CA");
                c_8215692x = m_8868969(c_8215692x, "CB");
            } else if ("ViDF".equals(string)) {
                c_8215692x = m_8868969(c_8215692x, "CA");
                c_8215692x = m_8868969(c_8215692x, "CB");
                c_8215692x = m_8868969(c_8215692x, "CC");
                c_8215692x = m_8868969(c_8215692x, "CD");
            }

            return c_8215692x;
        })).map(c_8215692::m_9862181);
        return c_8215692;
    }

    private static C_8215692<?> m_8868969(C_8215692<?> c_8215692, String string) {
        return c_8215692.m_4434135(string).flatMap(C_8215692::m_3169012).isPresent()
            ? c_8215692.m_8354728(string, C_2770879.m_4384087(c_8215692.m_5130177(string) << 4))
            : c_8215692;
    }
}

