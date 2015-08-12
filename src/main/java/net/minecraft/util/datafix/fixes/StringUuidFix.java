package net.minecraft.util.datafix.fixes;

import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class StringUuidFix implements DataFix {
    @Override
    public int getVersion() {
        return 108;
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if (nbtCompound.contains("UUID", 8)) {
            nbtCompound.putUuid("UUID", UUID.fromString(nbtCompound.getString("UUID")));
        }

        return nbtCompound;
    }
}

