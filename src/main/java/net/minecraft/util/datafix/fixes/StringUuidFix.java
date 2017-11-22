package net.minecraft.util.datafix.fixes;

import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class StringUuidFix extends DataFix {
    public StringUuidFix(int i) {
        super(i);
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if (nbtCompound.contains("UUID", 8)) {
            nbtCompound.putUuid("UUID", UUID.fromString(nbtCompound.getString("UUID")));
        }

        return nbtCompound;
    }
}

