package net.minecraft.util.datafix.fixes;

import java.util.UUID;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_22499196;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_78351241;

public class StringUuidFix extends C_78351241 {
    public StringUuidFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        return this.m_72574737(
            "EntityStringUuidFix",
            this.m_72622138().m_12844247(C_17592268.f_06849254),
            c_32811432 -> c_32811432.m_21880976(
                C_17592268.m_72489512(),
                c_22499196 -> {
                    if (c_22499196.m_58132698("UUID").flatMap(C_22499196::m_14072185).isPresent()) {
                        UUID uUID = UUID.fromString(c_22499196.m_54032749("UUID"));
                        return c_22499196.m_02104771("UUID")
                            .m_19569765("UUIDMost", c_22499196.m_77152608(uUID.getMostSignificantBits()))
                            .m_19569765("UUIDLeast", c_22499196.m_77152608(uUID.getLeastSignificantBits()));
                    } else {
                        return c_22499196;
                    }
                }
            )
        );
    }
}

