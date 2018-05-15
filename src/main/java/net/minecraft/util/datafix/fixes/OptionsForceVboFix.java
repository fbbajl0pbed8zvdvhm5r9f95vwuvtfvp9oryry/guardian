package net.minecraft.util.datafix.fixes;

import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_6383824;

public class OptionsForceVboFix extends C_2182729 {
    public OptionsForceVboFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        return this.m_2540837(
            "OptionsForceVBOFix", this.m_6724949().m_2073957(C_3580359.f_8066837), c_2062529 -> c_2062529.m_9613191(C_3580359.m_4619061(), nbtCompound -> {
                nbtCompound.putString("useVbo", "true");
                return nbtCompound;
            })
        );
    }
}

