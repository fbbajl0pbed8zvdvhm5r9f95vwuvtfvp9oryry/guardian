package net.minecraft.util.datafix.fixes;

import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_32811432;
import net.minecraft.unmapped.C_44893374;

public class ShulkerBoxColorFix extends C_44893374 {
    public ShulkerBoxColorFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl, "BlockEntityShulkerBoxColorFix", C_17592268.f_52617100, "minecraft:shulker_box");
    }

    @Override
    protected C_32811432<?> m_25970257(C_32811432<?> c_32811432) {
        return c_32811432.m_21880976(C_17592268.m_72489512(), nbtCompound -> {
            nbtCompound.remove("Color");
            return nbtCompound;
        });
    }
}

