package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

public class C_0949143 extends C_2182729 {
    public C_0949143(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_4742812<NbtCompound> c_4742812 = C_3580359.m_3300846().m_5629522();
        return this.m_2540837(
            "BlockEntityCustomNameToComponentFix",
            this.m_6724949().m_2073957(C_3580359.f_2715054),
            c_2062529 -> c_2062529.m_5404462(c_4742812, C_3580359.m_3300846(), nbtCompound -> {
                if (nbtCompound.contains("CustomName", 8)) {
                    String string = nbtCompound.getString("CustomName");
                    if (string.isEmpty()) {
                        nbtCompound.remove("CustomName");
                    } else {
                        nbtCompound.putString("CustomName", Text.Serializer.toJson(new LiteralText(string)));
                    }
                }

                return nbtCompound;
            }, false)
        );
    }
}

