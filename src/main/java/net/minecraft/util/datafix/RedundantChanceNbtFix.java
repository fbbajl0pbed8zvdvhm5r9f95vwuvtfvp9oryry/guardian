package net.minecraft.util.datafix;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_78351241;
import net.minecraft.unmapped.C_82644596;

public class RedundantChanceNbtFix extends C_78351241 {
    public RedundantChanceNbtFix(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_82644596<NbtCompound> c_82644596 = C_17592268.m_30097819().m_83153719();
        return this.m_72574737(
            "EntityRedundantChanceTagsFix",
            this.m_72622138().m_12844247(C_17592268.f_06849254),
            c_32811432 -> c_32811432.m_91467847(
                c_82644596,
                C_17592268.m_30097819(),
                nbtCompound -> {
                    if (nbtCompound.contains("HandDropChances", 9)) {
                        NbtList nbtList = nbtCompound.getList("HandDropChances", 5);
                        if (nbtList.size() == 2 && nbtList.getFloat(0) == 0.0F && nbtList.getFloat(1) == 0.0F) {
                            nbtCompound.remove("HandDropChances");
                        }
                    }

                    if (nbtCompound.contains("ArmorDropChances", 9)) {
                        NbtList nbtList2 = nbtCompound.getList("ArmorDropChances", 5);
                        if (nbtList2.size() == 4
                            && nbtList2.getFloat(0) == 0.0F
                            && nbtList2.getFloat(1) == 0.0F
                            && nbtList2.getFloat(2) == 0.0F
                            && nbtList2.getFloat(3) == 0.0F) {
                            nbtCompound.remove("ArmorDropChances");
                        }
                    }

                    return nbtCompound;
                },
                false
            )
        );
    }
}

