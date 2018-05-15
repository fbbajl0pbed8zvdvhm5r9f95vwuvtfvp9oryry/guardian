package net.minecraft.util.datafix.fixes;

import java.util.UUID;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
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
            c_32811432 -> c_32811432.m_21880976(C_17592268.m_72489512(), nbtCompound -> {
                if (nbtCompound.contains("UUID", 8)) {
                    nbtCompound.putUuid("UUID", UUID.fromString(nbtCompound.getString("UUID")));
                }

                return nbtCompound;
            })
        );
    }
}

