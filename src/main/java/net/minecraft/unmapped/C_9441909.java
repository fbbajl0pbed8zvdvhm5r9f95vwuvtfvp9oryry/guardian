package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;

public class C_9441909 extends C_6128795 {
    public C_9441909(int i, boolean bl) {
        super(i, bl, "BlockEntityBannerColorFix", C_3580359.f_2715054, "minecraft:banner");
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
        C_4742812<NbtCompound> c_4742812 = C_3580359.m_3300846().m_5629522();
        return c_2062529.m_1112527(c_4742812, this.m_9888902(c_2062529.m_9099615(c_4742812)));
    }
}

