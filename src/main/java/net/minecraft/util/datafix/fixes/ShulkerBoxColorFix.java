package net.minecraft.util.datafix.fixes;

import net.minecraft.unmapped.C_2062529;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_6128795;

public class ShulkerBoxColorFix extends C_6128795 {
    public ShulkerBoxColorFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl, "BlockEntityShulkerBoxColorFix", C_3580359.f_2715054, "minecraft:shulker_box");
    }

    @Override
    protected C_2062529<?> m_1233574(C_2062529<?> c_2062529) {
        return c_2062529.m_9613191(C_3580359.m_4619061(), nbtCompound -> {
            nbtCompound.remove("Color");
            return nbtCompound;
        });
    }
}

