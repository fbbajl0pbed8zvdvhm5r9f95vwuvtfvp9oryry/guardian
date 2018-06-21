package net.minecraft.util.datafix.fixes;

import java.util.Locale;
import java.util.Optional;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_22499196;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_78351241;

public class LowerCaseLanguageFix extends C_78351241 {
    public LowerCaseLanguageFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        return this.m_72574737(
            "OptionsLowerCaseLanguageFix",
            this.m_72622138().m_12844247(C_17592268.f_45007476),
            c_32811432 -> c_32811432.m_21880976(C_17592268.m_72489512(), c_22499196 -> {
                Optional<String> optional = c_22499196.m_58132698("lang").flatMap(C_22499196::m_14072185);
                return optional.isPresent() ? c_22499196.m_19569765("lang", c_22499196.m_87124683(optional.get().toLowerCase(Locale.ROOT))) : c_22499196;
            })
        );
    }
}

