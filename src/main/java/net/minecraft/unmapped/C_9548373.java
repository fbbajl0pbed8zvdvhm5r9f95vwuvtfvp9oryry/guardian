package net.minecraft.unmapped;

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
        C_8215692<?> c_8215692 = c_2062529.m_9099615(C_3580359.m_4619061());
        int i = c_8215692.m_5130177("Record");
        if (i > 0) {
            c_8215692.m_4282120("Record");
            String string = C_4434994.m_9043352(ItemIdFix.m_5214377(i), 0);
            if (string != null) {
                C_8215692<?> c_82156922 = new C_8215692<>(c_2062529.m_1031470());
                c_82156922 = c_82156922.m_8354728("id", c_82156922.m_7591689(string));
                c_82156922 = c_82156922.m_8354728("Count", c_82156922.m_5470005((byte)1));
                return c_2062529.m_2792316(
                        c_4742812,
                        c_94753582.m_6462567(c_82156922).m_2074969().orElseThrow(() -> new IllegalStateException("Could not create record item stack."))
                    )
                    .m_1112527(C_3580359.m_4619061(), c_8215692);
            }
        }

        return c_2062529;
    }
}

