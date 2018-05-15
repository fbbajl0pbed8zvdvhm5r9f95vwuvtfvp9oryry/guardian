package net.minecraft.unmapped;

public class C_7316932 extends C_2182729 {
    public C_7316932(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        return this.m_2540837(
            "OptionsKeyTranslationFix",
            this.m_6724949().m_2073957(C_3580359.f_8066837),
            c_2062529 -> c_2062529.m_9613191(C_3580359.m_4619061(), nbtCompound -> {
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

