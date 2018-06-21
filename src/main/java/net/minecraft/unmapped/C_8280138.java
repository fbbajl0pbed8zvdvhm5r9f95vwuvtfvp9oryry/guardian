package net.minecraft.unmapped;

import java.util.Objects;
import java.util.Optional;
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
            c_2062529 -> c_2062529.m_9613191(C_3580359.m_4619061(), c_8215692 -> {
                Optional<String> optional = c_2062529.m_3064709(c_4742812);
                return optional.isPresent() && Objects.equals(optional.get(), "minecraft:commandblock_minecart") ? c_8215692 : m_4475881(c_8215692);
            })
        );
    }

    public static C_8215692<?> m_4475881(C_8215692<?> c_8215692) {
        String string = c_8215692.m_6577351("CustomName");
        return string.isEmpty()
            ? c_8215692.m_4282120("CustomName")
            : c_8215692.m_8354728("CustomName", c_8215692.m_7591689(Text.Serializer.toJson(new LiteralText(string))));
    }
}

