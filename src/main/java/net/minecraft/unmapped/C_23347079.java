package net.minecraft.unmapped;

import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

public class C_23347079 extends C_78351241 {
    public C_23347079(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        return this.m_72574737(
            "BlockEntityCustomNameToComponentFix",
            this.m_72622138().m_12844247(C_17592268.f_52617100),
            c_32811432 -> c_32811432.m_21880976(C_17592268.m_72489512(), nbtCompound -> {
                if (nbtCompound.contains("CustomName", 8)) {
                    String string = nbtCompound.getString("CustomName");
                    if (string.isEmpty()) {
                        nbtCompound.remove("CustomName");
                    } else {
                        nbtCompound.putString("CustomName", Text.Serializer.toJson(new LiteralText(string)));
                    }
                }

                return nbtCompound;
            })
        );
    }
}

