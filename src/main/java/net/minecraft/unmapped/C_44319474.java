package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class C_44319474 extends DataFix {
    public C_44319474(int i) {
        super(i);
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        String string = nbtCompound.getString("Name");
        if (string.equals("minecraft:flowing_water")) {
            nbtCompound.putString("Name", "minecraft:water");
        } else if (string.equals("minecraft:flowing_lava")) {
            nbtCompound.putString("Name", "minecraft:lava");
        }

        return nbtCompound;
    }
}

