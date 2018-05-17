package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.Schema;

public interface C_15250604 {
    default NbtCompound m_19773155(Schema schema, NbtCompound nbtCompound) {
        int i = nbtCompound.contains("DataVersion", 99) ? nbtCompound.getInt("DataVersion") : -1;
        return i >= 1493 ? nbtCompound : this.m_33998567(schema, nbtCompound, i);
    }

    NbtCompound m_33998567(Schema schema, NbtCompound nbtCompound, int i);
}

