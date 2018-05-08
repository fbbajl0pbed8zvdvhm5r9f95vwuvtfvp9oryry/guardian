package net.minecraft.util.datafix;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4742812;
import net.minecraft.unmapped.C_6383824;

public class RedundantChanceNbtFix extends C_2182729 {
    public RedundantChanceNbtFix(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_4742812<NbtCompound> c_4742812 = C_3580359.m_3300846().m_5629522();
        return this.m_2540837(
            "EntityRedundantChanceTagsFix",
            this.m_6724949().m_2073957(C_3580359.f_1648932),
            c_2062529 -> c_2062529.m_5404462(
                c_4742812,
                C_3580359.m_3300846(),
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

