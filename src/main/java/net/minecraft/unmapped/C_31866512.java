package net.minecraft.unmapped;

import java.util.stream.Collectors;

public class C_31866512 extends C_78351241 {
    public C_31866512(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        return this.m_72574737(
            "OptionsKeyTranslationFix",
            this.m_72622138().m_12844247(C_17592268.f_45007476),
            c_32811432 -> c_32811432.m_21880976(
                C_17592268.m_72489512(), c_22499196 -> c_22499196.m_18835418().map(map -> c_22499196.m_13847146(map.entrySet().stream().map(entry -> {
                    if (entry.getKey().m_14072185().orElse("").startsWith("key_")) {
                        String string = entry.getValue().m_14072185().orElse("");
                        if (!string.startsWith("key.mouse") && !string.startsWith("scancode.")) {
                            return C_16692459.m_80240729(entry.getKey(), c_22499196.m_87124683("key.keyboard." + string.substring("key.".length())));
                        }
                    }

                    return C_16692459.m_80240729(entry.getKey(), entry.getValue());
                }).collect(Collectors.toMap(C_16692459::m_91473050, C_16692459::m_43755248)))).orElse(c_22499196)
            )
        );
    }
}

