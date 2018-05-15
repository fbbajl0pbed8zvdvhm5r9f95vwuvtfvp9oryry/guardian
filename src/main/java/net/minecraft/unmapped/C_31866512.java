package net.minecraft.unmapped;

public class C_31866512 extends C_78351241 {
    public C_31866512(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        return this.m_72574737(
            "OptionsKeyTranslationFix",
            this.m_72622138().m_12844247(C_17592268.f_45007476),
            c_32811432 -> c_32811432.m_21880976(C_17592268.m_72489512(), nbtCompound -> {
                for (String string : nbtCompound.getKeys()) {
                    if (string.startsWith("key_")) {
                        String string2 = nbtCompound.getString(string);
                        if (!string2.startsWith("key.mouse") && !string2.startsWith("scancode.")) {
                            nbtCompound.putString(string, "key.keyboard." + string2.substring("key.".length()));
                        }
                    }
                }

                return nbtCompound;
            })
        );
    }
}

