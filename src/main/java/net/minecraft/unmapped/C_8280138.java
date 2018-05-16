package net.minecraft.unmapped;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

public class C_8280138 extends C_2182729 {
    public C_8280138(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_4742812<String> c_4742812 = C_3580359.m_8534045("id", C_3580359.m_0433448());
        return this.m_2540837(
            "EntityCustomNameToComponentFix",
            this.m_6724949().m_2073957(C_3580359.f_1648932),
            c_2062529 -> c_2062529.m_9613191(C_3580359.m_4619061(), nbtCompound -> {
                Optional<String> optional = c_2062529.m_3064709(c_4742812);
                return optional.isPresent() && Objects.equals(optional.get(), "minecraft:commandblock_minecart") ? nbtCompound : m_4475881(nbtCompound);
            })
        );
    }

    public static NbtCompound m_4475881(NbtCompound nbtCompound) {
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

