package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;

public abstract class C_1743393 extends C_2182729 {
    public C_1743393(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_4742812<NbtCompound> c_4742812 = C_3580359.m_3300846().m_5629522();
        C_9100291.C_1267420<String> c_1267420 = (C_9100291.C_1267420<String>)this.m_6724949()
            .m_2073957(C_3580359.f_1648932)
            .m_6137936("id", -1)
            .orElseThrow(() -> new IllegalArgumentException("Not a choice type"));
        C_9100291.C_1267420<String> c_12674202 = (C_9100291.C_1267420<String>)this.m_5723448()
            .m_2073957(C_3580359.f_1648932)
            .m_6137936("id", -1)
            .orElseThrow(() -> new IllegalArgumentException("Not a choice type"));
        return this.m_8592687(
            this.m_3451345(),
            c_1267420,
            c_12674202,
            c_3327223 -> {
                NbtCompound nbtCompound = new C_2062529<>(c_1267420, c_3327223).m_9891260(c_4742812);
                String string = this.m_1505701(c_3327223.m_1278000(), nbtCompound);
                return (C_3327223<String, ?>)new C_2062529<>(c_12674202, C_3327223.m_4516495(string, c_3327223.m_2074969()))
                    .m_1112527(c_4742812, nbtCompound)
                    .m_1371192();
            }
        );
    }

    protected abstract String m_3451345();

    protected abstract String m_1505701(String string, NbtCompound nbtCompound);
}

