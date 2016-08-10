package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class ElderGuardianSplitFix implements DataFix {
    @Override
    public int getVersion() {
        return 700;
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

