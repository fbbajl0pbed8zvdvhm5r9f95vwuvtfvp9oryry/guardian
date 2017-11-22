package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class ElderGuardianSplitFix extends DataFix {
    public ElderGuardianSplitFix(int i) {
        super(i);
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if ("Guardian".equals(nbtCompound.getString("id"))) {
            if (nbtCompound.getBoolean("Elder")) {
                nbtCompound.putString("id", "ElderGuardian");
            }

            nbtCompound.remove("Elder");
        }

        return nbtCompound;
    }
}

