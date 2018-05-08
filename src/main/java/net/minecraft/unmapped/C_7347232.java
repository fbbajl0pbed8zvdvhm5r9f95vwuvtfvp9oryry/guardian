package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;

public class C_7347232 extends C_2182729 {
    public C_7347232(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_5723448().m_2073957(C_3580359.f_7140573);
        C_4742812<NbtCompound> c_4742812 = C_3580359.m_3300846().m_5629522();
        return this.m_0921830("SavedDataVillageCropFix", this.m_6724949().m_2073957(C_3580359.f_7140573), c_9475358, c_2062529 -> {
            NbtCompound nbtCompound = this.m_9828024(c_2062529.m_9099615(c_4742812));
            return c_9475358.m_9921340(nbtCompound).m_2074969().orElseThrow(() -> new IllegalStateException("Could not parse new village data."));
        });
    }

    private NbtCompound m_9828024(NbtCompound nbtCompound) {
        if (nbtCompound.contains("data", 10)) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("data");
            if (nbtCompound2.contains("Features", 10)) {
                NbtCompound nbtCompound3 = nbtCompound2.getCompound("Features");

                for (String string : nbtCompound3.getKeys()) {
                    if (nbtCompound3.contains(string, 10)) {
                        NbtCompound nbtCompound4 = nbtCompound3.getCompound(string);
                        if (nbtCompound4.contains("Children", 9)) {
                            NbtList nbtList = nbtCompound4.getList("Children", 10);

                            for (int i = 0; i < nbtList.size(); i++) {
                                NbtCompound nbtCompound5 = nbtList.getCompound(i);
                                String string2 = nbtCompound5.getString("id");
                                if ("ViF".equals(string2)) {
                                    m_4445110(nbtCompound5, "CA");
                                    m_4445110(nbtCompound5, "CB");
                                } else if ("ViDF".equals(string2)) {
                                    m_4445110(nbtCompound5, "CA");
                                    m_4445110(nbtCompound5, "CB");
                                    m_4445110(nbtCompound5, "CC");
                                    m_4445110(nbtCompound5, "CD");
                                }
                            }
                        }
                    }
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

