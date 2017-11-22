package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.datafix.DataFix;

public class C_23486015 extends DataFix {
    public C_23486015(int i) {
        super(i);
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        String string = nbtCompound.getString("id");
        boolean bl = "minecraft:shield".equals(string);
        if ("minecraft:banner".equals(string) || bl) {
            if (bl && nbtCompound.contains("Base", 99)) {
                nbtCompound.putInt("Base", 15 - nbtCompound.getInt("Base"));
            }

            if (nbtCompound.contains("Patterns", 9)) {
                NbtList nbtList = nbtCompound.getList("Patterns", 10);

                for (int i = 0; i < nbtList.size(); i++) {
                    NbtCompound nbtCompound2 = nbtList.getCompound(i);
                    nbtCompound2.putInt("Color", 15 - nbtCompound2.getInt("Color"));
                }
            }
        }

        return nbtCompound;
    }
}

