package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class C_31866512 implements DataFix {
    @Override
    public int getVersion() {
        return 1446;
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        for (String string : nbtCompound.getKeys()) {
            if (string.startsWith("key_")) {
                String string2 = nbtCompound.getString(string);
                if (!string2.startsWith("key.mouse") && !string2.startsWith("scancode.")) {
                    nbtCompound.putString(string, "key.keyboard." + string2.substring("key.".length()));
                }
            }
        }

        return nbtCompound;
    }
}

