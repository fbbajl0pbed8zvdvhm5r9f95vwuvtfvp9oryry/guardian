package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;

public class C_20331851 extends C_78351241 {
    public C_20331851(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_25473915().m_12844247(C_17592268.f_73426393);
        C_82644596<NbtCompound> c_82644596 = C_17592268.m_30097819().m_83153719();
        return this.m_17688254("SavedDataVillageCropFix", this.m_72622138().m_12844247(C_17592268.f_73426393), c_50967849, c_32811432 -> {
            NbtCompound nbtCompound = this.m_33769027(c_32811432.m_13619890(c_82644596));
            return c_50967849.m_85950793(nbtCompound).m_43755248().orElseThrow(() -> new IllegalStateException("Could not parse new village data."));
        });
    }

    private NbtCompound m_33769027(NbtCompound nbtCompound) {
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
                                    m_23093520(nbtCompound5, "CA");
                                    m_23093520(nbtCompound5, "CB");
                                } else if ("ViDF".equals(string2)) {
                                    m_23093520(nbtCompound5, "CA");
                                    m_23093520(nbtCompound5, "CB");
                                    m_23093520(nbtCompound5, "CC");
                                    m_23093520(nbtCompound5, "CD");
                                }
                            }
                        }
                    }
                }
            }
        }

        return nbtCompound;
    }

    private static void m_23093520(NbtCompound nbtCompound, String string) {
        if (nbtCompound.contains(string, 99)) {
            nbtCompound.put(string, C_80754635.m_46884624(nbtCompound.getInt(string) << 4));
        }
    }
}

