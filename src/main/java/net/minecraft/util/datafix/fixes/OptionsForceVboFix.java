package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class OptionsForceVboFix extends DataFix {
    public OptionsForceVboFix(int i) {
        super(i);
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        nbtCompound.putString("useVbo", "true");
        return nbtCompound;
    }
}

