package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;

public class C_7316932 extends C_2182729 {
    public C_7316932(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_4742812<NbtCompound> c_4742812 = C_3580359.m_3300846().m_5629522();
        return this.m_2540837("OptionsKeyTranslationFix", this.m_6724949().m_2073957(C_3580359.f_8066837), c_2062529 -> {
            NbtCompound nbtCompound = c_2062529.m_9099615(c_4742812);

            for (String string : nbtCompound.getKeys()) {
                if (string.startsWith("key_")) {
                    String string2 = nbtCompound.getString(string);
                    if (!string2.startsWith("key.mouse") && !string2.startsWith("scancode.")) {
                        nbtCompound.putString(string, "key.keyboard." + string2.substring("key.".length()));
                    }
                }
            }

            return c_2062529.m_1112527(c_4742812, nbtCompound);
        });
    }
}

