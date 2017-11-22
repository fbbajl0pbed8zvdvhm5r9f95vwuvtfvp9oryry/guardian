package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;
import net.minecraft.util.datafix.fixes.ItemIdFix;

public class C_26584199 extends DataFix {
    public C_26584199(int i) {
        super(i);
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if ("minecraft:jukebox".equals(nbtCompound.getString("id"))) {
            int i = nbtCompound.getInt("Record");
            if (i > 0) {
                nbtCompound.remove("Record");
                String string = C_37931705.m_24001424(ItemIdFix.m_54831254(i), 0);
                if (string != null) {
                    NbtCompound nbtCompound2 = new NbtCompound();
                    nbtCompound2.putString("id", string);
                    nbtCompound2.putByte("Count", (byte)1);
                    nbtCompound.put("RecordItem", nbtCompound2);
                }
            }
        }

        return nbtCompound;
    }
}

