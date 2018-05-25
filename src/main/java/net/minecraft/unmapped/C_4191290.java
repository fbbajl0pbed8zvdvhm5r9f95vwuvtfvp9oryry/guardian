package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.Schema;

public interface C_4191290 {
    default NbtCompound m_0799991(Schema schema, NbtCompound nbtCompound) {
        return this.m_4743218(schema, nbtCompound, 1496);
    }

    default NbtCompound m_4743218(Schema schema, NbtCompound nbtCompound, int i) {
        int j = nbtCompound.contains("DataVersion", 99) ? nbtCompound.getInt("DataVersion") : -1;
        return j >= i ? nbtCompound : this.m_0634300(schema, nbtCompound, j, i);
    }

    @Environment(EnvType.CLIENT)
    default NbtCompound m_4085122(Schema schema, NbtCompound nbtCompound, int i) {
        return this.m_0634300(schema, nbtCompound, i, 1496);
    }

    NbtCompound m_0634300(Schema schema, NbtCompound nbtCompound, int i, int j);
}

