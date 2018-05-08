package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_78351241;
import net.minecraft.unmapped.C_82644596;

public class OptionsForceVboFix extends C_78351241 {
    public OptionsForceVboFix(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_82644596<NbtCompound> c_82644596 = C_17592268.m_30097819().m_83153719();
        return this.m_72574737("OptionsForceVBOFix", this.m_72622138().m_12844247(C_17592268.f_45007476), c_32811432 -> {
            NbtCompound nbtCompound = c_32811432.m_13619890(c_82644596);
            nbtCompound.putString("useVbo", "true");
            return c_32811432.m_57521111(c_82644596, nbtCompound);
        });
    }
}

