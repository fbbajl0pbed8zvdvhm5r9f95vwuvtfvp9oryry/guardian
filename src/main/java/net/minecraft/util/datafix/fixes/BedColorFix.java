package net.minecraft.util.datafix.fixes;

import net.minecraft.item.DyeColor;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class BedColorFix extends DataFix {
    public BedColorFix(int i) {
        super(i);
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if ("minecraft:bed".equals(nbtCompound.getString("id")) && nbtCompound.getShort("Damage") == 0) {
            nbtCompound.putShort("Damage", (short)DyeColor.RED.getId());
        }

        return nbtCompound;
    }
}

