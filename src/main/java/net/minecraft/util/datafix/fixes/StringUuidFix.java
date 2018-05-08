package net.minecraft.util.datafix.fixes;

import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_78351241;
import net.minecraft.unmapped.C_82644596;

public class StringUuidFix extends C_78351241 {
    public StringUuidFix(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_82644596<NbtCompound> c_82644596 = C_17592268.m_30097819().m_83153719();
        return this.m_72574737(
            "EntityStringUuidFix",
            this.m_72622138().m_12844247(C_17592268.f_06849254),
            c_32811432 -> c_32811432.m_91467847(c_82644596, C_17592268.m_30097819(), nbtCompound -> {
                if (nbtCompound.contains("UUID", 8)) {
                    nbtCompound.putUuid("UUID", UUID.fromString(nbtCompound.getString("UUID")));
                }

                return nbtCompound;
            }, false)
        );
    }
}

