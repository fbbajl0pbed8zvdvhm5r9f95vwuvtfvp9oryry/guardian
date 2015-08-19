package net.minecraft.util.datafix;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;

public class RedundantChanceNbtFix implements DataFix {
    @Override
    public int getVersion() {
        return 113;
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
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
    }
}

