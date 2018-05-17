package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;

public class C_7347232 extends C_2182729 {
    public C_7347232(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_5723448().m_2073957(C_3580359.f_0114598);
        return this.m_0921830("SavedDataVillageCropFix", this.m_6724949().m_2073957(C_3580359.f_0114598), c_9475358, c_2062529 -> {
            NbtCompound nbtCompound = this.m_9828024(c_2062529.m_9099615(C_3580359.m_4619061()));
            return c_9475358.m_9921340(nbtCompound).m_2074969().orElseThrow(() -> new IllegalStateException("Could not parse new village data."));
        });
    }

    private NbtCompound m_9828024(NbtCompound nbtCompound) {
        if (nbtCompound.contains("Children", 9)) {
            NbtList nbtList = nbtCompound.getList("Children", 10);

            for (int i = 0; i < nbtList.size(); i++) {
                NbtCompound nbtCompound2 = nbtList.getCompound(i);
                String string = nbtCompound2.getString("id");
                if ("ViF".equals(string)) {
                    m_4445110(nbtCompound2, "CA");
                    m_4445110(nbtCompound2, "CB");
                } else if ("ViDF".equals(string)) {
                    m_4445110(nbtCompound2, "CA");
                    m_4445110(nbtCompound2, "CB");
                    m_4445110(nbtCompound2, "CC");
                    m_4445110(nbtCompound2, "CD");
                }
            }
        }

        return nbtCompound;
    }

    private static void m_4445110(NbtCompound nbtCompound, String string) {
        if (nbtCompound.contains(string, 99)) {
            nbtCompound.put(string, C_2770879.m_4384087(nbtCompound.getInt(string) << 4));
        }
    }
}

