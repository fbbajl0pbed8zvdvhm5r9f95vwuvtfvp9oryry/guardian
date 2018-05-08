package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;

public class C_15874933 extends C_78351241 {
    public C_15874933(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_82644596<NbtCompound> c_82644596 = C_17592268.m_30097819().m_83153719();
        return this.m_72574737("BlockStateStructureTemplateFix", this.m_72622138().m_12844247(C_17592268.f_38658452), c_32811432 -> {
            NbtCompound nbtCompound = c_32811432.m_13619890(c_82644596);
            return c_32811432.m_57521111(c_82644596, C_80754635.m_11299400(nbtCompound));
        });
    }
}

