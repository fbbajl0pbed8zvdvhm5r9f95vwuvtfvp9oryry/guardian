package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.Schema;

public interface C_15250604 {
    default NbtCompound m_72608498(Schema schema, NbtCompound nbtCompound) {
        return (NbtCompound)this.m_19773155(schema, new C_22499196<>(C_30519644.C_65810824.INSTANCE, nbtCompound), 1504).m_42157289();
    }

    default <T> C_22499196<T> m_89272659(Schema schema, C_22499196<T> c_22499196) {
        return this.m_19773155(schema, c_22499196, 1504);
    }

    default <T> C_22499196<T> m_19773155(Schema schema, C_22499196<T> c_22499196, int i) {
        int j = c_22499196.m_58132698("DataVersion").flatMap(C_22499196::m_12658505).orElse(-1).intValue();
        return j >= i ? c_22499196 : this.m_33998567(schema, c_22499196, j, i);
    }

    default NbtCompound m_91122869(Schema schema, NbtCompound nbtCompound, int i) {
        return this.m_04218846(schema, nbtCompound, i, 1504);
    }

    default NbtCompound m_04218846(Schema schema, NbtCompound nbtCompound, int i, int j) {
        return (NbtCompound)this.m_33998567(schema, new C_22499196<>(C_30519644.C_65810824.INSTANCE, nbtCompound), i, j).m_42157289();
    }

    <T> C_22499196<T> m_33998567(Schema schema, C_22499196<T> c_22499196, int i, int j);
}

