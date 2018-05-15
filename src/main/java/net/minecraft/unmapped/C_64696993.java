package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class C_64696993 extends C_78351241 {
    public C_64696993(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    private NbtCompound m_67619037(NbtCompound nbtCompound) {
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
    public C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_72622138().m_12844247(C_17592268.f_31537164);
        C_82644596<?> c_82644596 = c_50967849.m_75424284("tag");
        return this.m_72574737(
            "ItemCustomNameToComponentFix",
            c_50967849,
            c_32811432 -> c_32811432.m_93288156(c_82644596, c_32811432x -> c_32811432x.m_21880976(C_17592268.m_72489512(), this::m_67619037))
        );
    }
}

