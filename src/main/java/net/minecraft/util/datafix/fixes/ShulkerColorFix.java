package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_2062529;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4742812;
import net.minecraft.unmapped.C_6128795;

public class ShulkerColorFix extends C_6128795 {
    public ShulkerColorFix(int i, boolean bl) {
        super(i, bl, "EntityShulkerColorFix", C_3580359.f_1648932, "minecraft:shulker");
    }

    public NbtCompound m_9757596(NbtCompound nbtCompound) {
        if (!nbtCompound.contains("Color", 99)) {
            nbtCompound.putByte("Color", (byte)10);
        }

        return nbtCompound;
    }

    @Override
    protected C_2062529<?> m_1233574(C_2062529<?> c_2062529) {
        C_4742812<NbtCompound> c_4742812 = C_3580359.m_3300846().m_5629522();
        NbtCompound nbtCompound = c_2062529.m_9099615(c_4742812);
        return c_2062529.m_1112527(c_4742812, this.m_9757596(nbtCompound));
    }
}

