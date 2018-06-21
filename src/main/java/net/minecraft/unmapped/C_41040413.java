package net.minecraft.unmapped;

public abstract class C_41040413 extends C_78351241 {
    public C_41040413(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_57879492.C_86853855<String> c_86853855 = (C_57879492.C_86853855<String>)this.m_72622138().m_86566201(C_17592268.f_06849254);
        C_57879492.C_86853855<String> c_868538552 = (C_57879492.C_86853855<String>)this.m_25473915().m_86566201(C_17592268.f_06849254);
        return this.m_18511858(
            this.m_97614322(),
            c_86853855,
            c_868538552,
            c_30519644 -> c_16692459 -> {
                String string = c_16692459.m_91473050();
                C_50967849<?> c_50967849 = c_86853855.m_49908730().get(string);
                C_16692459<String, C_32811432<?>> c_166924592 = this.m_77350499(string, this.m_37923963(c_16692459.m_43755248(), c_30519644, c_50967849));
                C_50967849<?> c_509678492 = c_868538552.m_49908730().get(c_166924592.m_91473050());
                if (!c_509678492.m_26727293(c_166924592.m_43755248().m_42817709(), true)) {
                    throw new IllegalStateException(
                        String.format("Dynamic type check failed: %s not equal to %s", c_509678492, c_166924592.m_43755248().m_42817709())
                    );
                } else {
                    return C_16692459.m_80240729(c_166924592.m_91473050(), c_166924592.m_43755248().m_90848313());
                }
            }
        );
    }

    private <A> C_32811432<A> m_37923963(Object object, C_30519644<?> c_30519644, C_50967849<A> c_50967849) {
        return new C_32811432<>(c_50967849, c_30519644, (A)object);
    }

    protected abstract String m_97614322();

    protected abstract C_16692459<String, C_32811432<?>> m_77350499(String string, C_32811432<?> c_32811432);
}

