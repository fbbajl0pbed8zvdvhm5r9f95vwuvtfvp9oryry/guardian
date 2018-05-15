package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;

public class C_6106848 extends C_6128795 {
    public C_6106848(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl, "BlockEntityBlockStateFix", C_3580359.f_2715054, "minecraft:piston");
    }

    @Override
    protected C_2062529<?> m_1233574(C_2062529<?> c_2062529) {
        C_9475358<?> c_9475358 = this.m_5723448().m_4560934("minecraft:piston");
        C_9475358<?> c_94753582 = c_9475358.m_7960740("blockState");
        C_4742812<?> c_4742812 = C_3580359.m_8534045("blockState", c_94753582);
        NbtCompound nbtCompound = c_2062529.m_9099615(C_3580359.m_4619061());
        int i = nbtCompound.getInt("blockId");
        nbtCompound.remove("blockId");
        int j = nbtCompound.getInt("blockData") & 15;
        nbtCompound.remove("blockData");
        NbtCompound nbtCompound2 = C_2770879.m_4384087(i << 4 | j);
        C_2062529<?> c_20625292 = c_9475358.m_2938451().orElseThrow(() -> new IllegalStateException("Could not create new piston block entity."));
        return c_20625292.m_1112527(C_3580359.m_4619061(), nbtCompound)
            .m_2792316(
                c_4742812,
                c_94753582.m_9921340(nbtCompound2).m_2074969().orElseThrow(() -> new IllegalStateException("Could not parse newly created block state tag."))
            );
    }
}

