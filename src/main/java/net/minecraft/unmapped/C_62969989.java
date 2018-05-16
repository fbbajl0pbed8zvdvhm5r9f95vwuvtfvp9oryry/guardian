package net.minecraft.unmapped;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

public class C_62969989 extends C_78351241 {
    public C_62969989(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_82644596<String> c_82644596 = C_17592268.m_30143339("id", C_17592268.m_73240577());
        return this.m_72574737(
            "EntityCustomNameToComponentFix",
            this.m_72622138().m_12844247(C_17592268.f_06849254),
            c_32811432 -> c_32811432.m_21880976(C_17592268.m_72489512(), nbtCompound -> {
                Optional<String> optional = c_32811432.m_76937684(c_82644596);
                return optional.isPresent() && Objects.equals(optional.get(), "minecraft:commandblock_minecart") ? nbtCompound : m_09242472(nbtCompound);
            })
        );
    }

    public static NbtCompound m_09242472(NbtCompound nbtCompound) {
        if (nbtCompound.contains("CustomName", 8)) {
            String string = nbtCompound.getString("CustomName");
            if (string.isEmpty()) {
                nbtCompound.remove("CustomName");
            } else {
                nbtCompound.putString("CustomName", Text.Serializer.toJson(new LiteralText(string)));
            }
        }

        return nbtCompound;
    }
}

