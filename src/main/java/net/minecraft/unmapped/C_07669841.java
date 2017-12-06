package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class C_07669841 extends DataFix {
    public C_07669841(int i) {
        super(i);
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        String string = nbtCompound.getString("id");
        if ("minecraft:filled_map".equals(string)) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("tag");
            nbtCompound2.putInt("map", nbtCompound.getInt("Damage"));
            nbtCompound.put("tag", nbtCompound2);
        }

        return nbtCompound;
    }
}

