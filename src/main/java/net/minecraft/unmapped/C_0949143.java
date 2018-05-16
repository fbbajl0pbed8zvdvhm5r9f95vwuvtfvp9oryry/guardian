package net.minecraft.unmapped;

import java.util.Objects;
import java.util.Optional;

public class C_0949143 extends C_2182729 {
    public C_0949143(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_4742812<String> c_4742812 = C_3580359.m_8534045("id", C_3580359.m_0433448());
        return this.m_2540837(
            "BlockEntityCustomNameToComponentFix",
            this.m_6724949().m_2073957(C_3580359.f_2715054),
            c_2062529 -> c_2062529.m_9613191(C_3580359.m_4619061(), nbtCompound -> {
                Optional<String> optional = c_2062529.m_3064709(c_4742812);
                return optional.isPresent() && Objects.equals(optional.get(), "minecraft:command_block") ? nbtCompound : C_8280138.m_4475881(nbtCompound);
            })
        );
    }
}

