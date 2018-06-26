package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.Schema;

public interface C_4191290 {
    default NbtCompound m_0799991(Schema schema, NbtCompound nbtCompound) {
        return (NbtCompound)this.m_4743218(schema, new C_8215692<>(C_8785082.C_6083632.f_5425232, nbtCompound), 1504).m_5873097();
    }

    default <T> C_8215692<T> m_9769923(Schema schema, C_8215692<T> c_8215692) {
        return this.m_4743218(schema, c_8215692, 1504);
    }

    default <T> C_8215692<T> m_4743218(Schema schema, C_8215692<T> c_8215692, int i) {
        int j = c_8215692.m_4434135("DataVersion").flatMap(C_8215692::m_3169012).orElse(-1).intValue();
        return j >= i ? c_8215692 : this.m_0634300(schema, c_8215692, j, i);
    }

    default NbtCompound m_4085122(Schema schema, NbtCompound nbtCompound, int i) {
        return this.m_5605169(schema, nbtCompound, i, 1504);
    }

    default NbtCompound m_5605169(Schema schema, NbtCompound nbtCompound, int i, int j) {
        return (NbtCompound)this.m_0634300(schema, new C_8215692<>(C_8785082.C_6083632.f_5425232, nbtCompound), i, j).m_5873097();
    }

    <T> C_8215692<T> m_0634300(Schema schema, C_8215692<T> c_8215692, int i, int j);
}

