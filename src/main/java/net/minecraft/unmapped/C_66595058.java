package net.minecraft.unmapped;

import java.util.Objects;

public class C_66595058 extends C_78351241 {
    public C_66595058(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_72622138().m_12844247(C_17592268.f_92231324);
        C_50967849<?> c_509678492 = this.m_25473915().m_12844247(C_17592268.f_92231324);
        C_50967849<C_16692459<String, C_24124181<Integer, String>>> c_509678493 = C_17592268.m_65684056(
            C_17592268.f_92231324.m_39296074(), C_17592268.m_06571352(C_17592268.m_79412863(), C_17592268.m_73240577())
        );
        C_50967849<C_16692459<String, String>> c_509678494 = C_17592268.m_65684056(C_17592268.f_92231324.m_39296074(), C_17592268.m_73240577());
        if (Objects.equals(c_50967849, c_509678493) && Objects.equals(c_509678492, c_509678494)) {
            return this.m_18511858(
                "BlockNameFlatteningFix",
                c_509678493,
                c_509678494,
                c_30519644 -> c_16692459 -> c_16692459.m_12029887(
                    c_24124181 -> c_24124181.m_85412209(C_80754635::m_22769154, string -> C_80754635.m_50565347(C_16776919.m_37335615(string)))
                )
            );
        } else {
            throw new IllegalStateException("Expected and actual types don't match.");
        }
    }
}

