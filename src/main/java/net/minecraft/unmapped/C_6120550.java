package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;
import net.minecraft.util.math.Direction;

public class C_6120550 extends DataFix {
    public C_6120550(int i) {
        super(i);
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if ("minecraft:item_frame".equals(nbtCompound.getString("id")) && nbtCompound.contains("Facing", 99)) {
            nbtCompound.putByte("Facing", (byte)Direction.byIdHorizontal(nbtCompound.getByte("Facing")).getId());
        }

        return nbtCompound;
    }
}

