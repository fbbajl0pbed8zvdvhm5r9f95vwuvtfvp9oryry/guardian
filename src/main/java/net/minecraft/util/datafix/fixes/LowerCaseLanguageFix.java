package net.minecraft.util.datafix.fixes;

import java.util.Locale;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class LowerCaseLanguageFix extends DataFix {
    public LowerCaseLanguageFix(int i) {
        super(i);
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if (nbtCompound.contains("lang", 8)) {
            nbtCompound.putString("lang", nbtCompound.getString("lang").toLowerCase(Locale.ROOT));
        }

        return nbtCompound;
    }
}

