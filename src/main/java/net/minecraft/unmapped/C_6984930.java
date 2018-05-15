package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class C_6984930 extends C_2182729 {
    public C_6984930(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    private NbtCompound m_7776721(NbtCompound nbtCompound) {
        if (nbtCompound.contains("display", 10)) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("display");
            if (nbtCompound2.contains("Name", 8)) {
                nbtCompound2.putString("Name", Text.Serializer.toJson(new LiteralText(nbtCompound2.getString("Name"))));
            } else if (nbtCompound2.contains("LocName", 8)) {
                nbtCompound2.putString("Name", Text.Serializer.toJson(new TranslatableText(nbtCompound2.getString("LocName"))));
                nbtCompound2.remove("LocName");
            }
        }

        return nbtCompound;
    }

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_6724949().m_2073957(C_3580359.f_3739301);
        C_4742812<?> c_4742812 = c_9475358.m_7558365("tag");
        return this.m_2540837(
            "ItemCustomNameToComponentFix",
            c_9475358,
            c_2062529 -> c_2062529.m_4467880(c_4742812, c_2062529x -> c_2062529x.m_9613191(C_3580359.m_4619061(), this::m_7776721))
        );
    }
}

