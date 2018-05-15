package net.minecraft.unmapped;

import java.util.function.Function;

public abstract class C_9500687 extends C_2182729 {
    private final String f_7144340;

    public C_9500687(C_2367458 c_2367458, String string) {
        super(c_2367458, false);
        this.f_7144340 = string;
    }

    @Override
    public C_6383824 m_2569017() {
        C_4742812<C_3327223<String, String>> c_4742812 = C_3580359.m_8534045("id", C_3580359.m_5125751(C_3580359.f_6399317.typeName(), C_3580359.m_0433448()));
        return this.m_2540837(
            this.f_7144340,
            this.m_6724949().m_2073957(C_3580359.f_3739301),
            c_2062529 -> c_2062529.m_9613191(c_4742812, c_3327223 -> c_3327223.m_2027688(this::m_2076170))
        );
    }

    protected abstract String m_2076170(String string);

    public static C_2182729 m_4073060(C_2367458 c_2367458, String string, final Function<String, String> function) {
        return new C_9500687(c_2367458, string) {
            @Override
            protected String m_2076170(String string) {
                return function.apply(string);
            }
        };
    }
}

