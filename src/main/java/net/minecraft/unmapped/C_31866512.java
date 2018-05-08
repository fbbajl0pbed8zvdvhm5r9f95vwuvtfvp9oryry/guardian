package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;

public class C_31866512 extends C_78351241 {
    public C_31866512(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_82644596<NbtCompound> c_82644596 = C_17592268.m_30097819().m_83153719();
        return this.m_72574737("OptionsKeyTranslationFix", this.m_72622138().m_12844247(C_17592268.f_45007476), c_32811432 -> {
            NbtCompound nbtCompound = c_32811432.m_13619890(c_82644596);

            for (String string : nbtCompound.getKeys()) {
                if (string.startsWith("key_")) {
                    String string2 = nbtCompound.getString(string);
                    if (!string2.startsWith("key.mouse") && !string2.startsWith("scancode.")) {
                        nbtCompound.putString(string, "key.keyboard." + string2.substring("key.".length()));
                    }
                }
            }

            return c_32811432.m_57521111(c_82644596, nbtCompound);
        });
    }
}

