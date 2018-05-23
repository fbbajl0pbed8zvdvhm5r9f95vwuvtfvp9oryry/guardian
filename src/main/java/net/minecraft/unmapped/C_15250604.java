package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.Schema;

public interface C_15250604 {
    default NbtCompound m_72608498(Schema schema, NbtCompound nbtCompound) {
        return this.m_19773155(schema, nbtCompound, 1495);
    }

    default NbtCompound m_19773155(Schema schema, NbtCompound nbtCompound, int i) {
        int j = nbtCompound.contains("DataVersion", 99) ? nbtCompound.getInt("DataVersion") : -1;
        return j >= i ? nbtCompound : this.m_33998567(schema, nbtCompound, j, i);
    }

    @Environment(EnvType.CLIENT)
    default NbtCompound m_91122869(Schema schema, NbtCompound nbtCompound, int i) {
        return this.m_33998567(schema, nbtCompound, i, 1495);
    }

    NbtCompound m_33998567(Schema schema, NbtCompound nbtCompound, int i, int j);
}

