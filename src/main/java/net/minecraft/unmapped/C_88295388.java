package net.minecraft.unmapped;

import java.util.Objects;
import java.util.function.Function;

public abstract class C_88295388 extends C_78351241 {
    private final String f_50230621;

    public C_88295388(C_16776919 c_16776919, String string) {
        super(c_16776919, false);
        this.f_50230621 = string;
    }

    @Override
    public C_43273078 m_01806794() {
        C_50967849<C_16692459<String, String>> c_50967849 = C_17592268.m_65684056(C_17592268.f_88183208.m_39296074(), C_17592268.m_73240577());
        if (!Objects.equals(this.m_72622138().m_12844247(C_17592268.f_88183208), c_50967849)) {
            throw new IllegalStateException("item name type is not what was expected.");
        } else {
            return this.m_97858982(this.f_50230621, c_50967849, c_30519644 -> c_16692459 -> c_16692459.m_12029887(this::m_93065202));
        }
    }

    protected abstract String m_93065202(String string);

    public static C_78351241 m_25520958(C_16776919 c_16776919, String string, final Function<String, String> function) {
        return new C_88295388(c_16776919, string) {
            @Override
            protected String m_93065202(String string) {
                return function.apply(string);
            }
        };
    }
}

