package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.Schema;

public interface C_4191290 {
    default NbtCompound m_4743218(Schema schema, NbtCompound nbtCompound) {
        int i = nbtCompound.contains("DataVersion", 99) ? nbtCompound.getInt("DataVersion") : -1;
        return i >= 1493 ? nbtCompound : this.m_0634300(schema, nbtCompound, i);
    }

    NbtCompound m_0634300(Schema schema, NbtCompound nbtCompound, int i);
}

