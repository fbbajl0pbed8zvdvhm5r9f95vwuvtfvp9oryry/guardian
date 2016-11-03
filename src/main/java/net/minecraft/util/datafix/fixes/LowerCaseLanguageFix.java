package net.minecraft.util.datafix.fixes;

import java.util.Locale;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class LowerCaseLanguageFix implements DataFix {
    @Override
    public int getVersion() {
        return 816;
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if (nbtCompound.contains("lang", 8)) {
            nbtCompound.putString("lang", nbtCompound.getString("lang").toLowerCase(Locale.ROOT));
        }

        return nbtCompound;
    }
}

