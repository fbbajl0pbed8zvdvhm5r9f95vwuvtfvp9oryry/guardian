package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;

public class C_9441909 extends C_6128795 {
    public C_9441909(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl, "BlockEntityBannerColorFix", C_3580359.f_2715054, "minecraft:banner");
    }

    public NbtCompound m_9888902(NbtCompound nbtCompound) {
        if (nbtCompound.contains("Base", 99)) {
            nbtCompound.putInt("Base", 15 - nbtCompound.getInt("Base"));
        }

        if (nbtCompound.contains("Patterns", 9)) {
            NbtList nbtList = nbtCompound.getList("Patterns", 10);

            for (int i = 0; i < nbtList.size(); i++) {
                NbtCompound nbtCompound2 = nbtList.getCompound(i);
                nbtCompound2.putInt("Color", 15 - nbtCompound2.getInt("Color"));
            }
        }

        return nbtCompound;
    }

    @Override
    protected C_2062529<?> m_1233574(C_2062529<?> c_2062529) {
        return c_2062529.m_9613191(C_3580359.m_4619061(), this::m_9888902);
    }
}

