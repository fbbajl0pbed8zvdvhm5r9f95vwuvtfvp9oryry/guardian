package net.minecraft.unmapped;

public class C_08277653 extends C_78351241 {
    private final String f_32715690;
    private final C_17592268.C_73437414 f_30441918;

    public C_08277653(C_16776919 c_16776919, String string, C_17592268.C_73437414 c_73437414) {
        super(c_16776919, true);
        this.f_32715690 = string;
        this.f_30441918 = c_73437414;
    }

    @Override
    public C_43273078 m_01806794() {
        C_57879492.C_86853855<?> c_86853855 = this.m_72622138().m_86566201(this.f_30441918);
        C_57879492.C_86853855<?> c_868538552 = this.m_25473915().m_86566201(this.f_30441918);
        return this.m_58719120(this.f_32715690, c_86853855, c_868538552);
    }

    protected final <K> C_43273078 m_58719120(String string, C_57879492.C_86853855<K> c_86853855, C_57879492.C_86853855<?> c_868538552) {
        if (c_86853855.m_13373213() != c_868538552.m_13373213()) {
            throw new IllegalStateException("Could not inject: key type is not the same");
        }

        C_57879492.C_86853855<K> c_868538553 = (C_57879492.C_86853855<K>)c_868538552;
        return this.m_18511858(string, c_86853855, c_868538553, c_30519644 -> c_16692459 -> {
            if (!c_868538553.m_18331325(c_16692459.m_91473050())) {
                throw new IllegalArgumentException(String.format("Unknown type %s in %s ", c_16692459.m_91473050(), this.f_30441918));
            } else {
                return c_16692459;
            }
        });
    }
}

