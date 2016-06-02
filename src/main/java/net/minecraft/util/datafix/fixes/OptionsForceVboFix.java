package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class OptionsForceVboFix implements DataFix {
    @Override
    public int getVersion() {
        return 505;
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        nbtCompound.putString("useVbo", "true");
        return nbtCompound;
    }
}

