package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class ArmorStandSilentFix extends DataFix {
    public ArmorStandSilentFix(int i) {
        super(i);
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if ("ArmorStand".equals(nbtCompound.getString("id")) && nbtCompound.getBoolean("Silent") && !nbtCompound.getBoolean("Marker")) {
            nbtCompound.remove("Silent");
        }

        return nbtCompound;
    }
}

