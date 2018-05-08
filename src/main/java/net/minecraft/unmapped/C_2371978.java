package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;

public class C_2371978 extends C_2182729 {
    public C_2371978(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_4742812<NbtCompound> c_4742812 = C_3580359.m_3300846().m_5629522();
        return this.m_2540837("BlockStateStructureTemplateFix", this.m_6724949().m_2073957(C_3580359.f_5092771), c_2062529 -> {
            NbtCompound nbtCompound = c_2062529.m_9099615(c_4742812);
            return c_2062529.m_1112527(c_4742812, C_2770879.m_5749289(nbtCompound));
        });
    }
}

