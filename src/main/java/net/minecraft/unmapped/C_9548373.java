package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.fixes.ItemIdFix;

public class C_9548373 extends C_6128795 {
    public C_9548373(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl, "BlockEntityJukeboxFix", C_3580359.f_2715054, "minecraft:jukebox");
    }

    @Override
    protected C_2062529<?> m_1233574(C_2062529<?> c_2062529) {
        C_9475358<?> c_9475358 = this.m_6724949().m_4560934("minecraft:jukebox");
        C_9475358<?> c_94753582 = c_9475358.m_7960740("RecordItem");
        C_4742812<?> c_4742812 = C_3580359.m_8534045("RecordItem", c_94753582);
        NbtCompound nbtCompound = c_2062529.m_9099615(C_3580359.m_4619061());
        int i = nbtCompound.getInt("Record");
        if (i > 0) {
            nbtCompound.remove("Record");
            String string = C_4434994.m_9043352(ItemIdFix.m_5214377(i), 0);
            if (string != null) {
                NbtCompound nbtCompound2 = new NbtCompound();
                nbtCompound2.putString("id", string);
                nbtCompound2.putByte("Count", (byte)1);
                return c_2062529.m_2792316(
                        c_4742812,
                        c_94753582.m_9921340(nbtCompound2).m_2074969().orElseThrow(() -> new IllegalStateException("Could not create record item stack."))
                    )
                    .m_1112527(C_3580359.m_4619061(), nbtCompound);
            }
        }

        return c_2062529;
    }
}

