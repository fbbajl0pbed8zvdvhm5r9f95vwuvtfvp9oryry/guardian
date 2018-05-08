package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_2062529;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4742812;
import net.minecraft.unmapped.C_6128795;

public class ShulkerBoxColorFix extends C_6128795 {
    public ShulkerBoxColorFix(int i, boolean bl) {
        super(i, bl, "BlockEntityShulkerBoxColorFix", C_3580359.f_2715054, "minecraft:shulker_box");
    }

    @Override
    protected C_2062529<?> m_1233574(C_2062529<?> c_2062529) {
        C_4742812<NbtCompound> c_4742812 = C_3580359.m_3300846().m_5629522();
        NbtCompound nbtCompound = c_2062529.m_9099615(c_4742812);
        nbtCompound.remove("Color");
        return c_2062529.m_1112527(c_4742812, nbtCompound);
    }
}

