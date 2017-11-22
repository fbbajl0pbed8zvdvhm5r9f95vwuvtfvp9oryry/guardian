package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.datafix.DataFix;

public class C_20331851 extends DataFix {
    public C_20331851(int i) {
        super(i);
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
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

