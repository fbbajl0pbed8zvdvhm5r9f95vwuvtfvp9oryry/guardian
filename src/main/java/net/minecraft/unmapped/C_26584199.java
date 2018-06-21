package net.minecraft.unmapped;

import net.minecraft.util.datafix.fixes.ItemIdFix;

public class C_26584199 extends C_44893374 {
    public C_26584199(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl, "BlockEntityJukeboxFix", C_17592268.f_52617100, "minecraft:jukebox");
    }

    @Override
    protected C_32811432<?> m_25970257(C_32811432<?> c_32811432) {
        C_50967849<?> c_50967849 = this.m_72622138().m_74803327("minecraft:jukebox");
        C_50967849<?> c_509678492 = c_50967849.m_14105428("RecordItem");
        C_82644596<?> c_82644596 = C_17592268.m_30143339("RecordItem", c_509678492);
        C_22499196<?> c_22499196 = c_32811432.m_13619890(C_17592268.m_72489512());
        int i = c_22499196.m_62446335("Record");
        if (i > 0) {
            c_22499196.m_02104771("Record");
            String string = C_37931705.m_24001424(ItemIdFix.m_54831254(i), 0);
            if (string != null) {
                C_22499196<?> c_224991962 = new C_22499196<>(c_32811432.m_50879930());
                c_224991962 = c_224991962.m_19569765("id", c_224991962.m_87124683(string));
                c_224991962 = c_224991962.m_19569765("Count", c_224991962.m_39078229((byte)1));
                return c_32811432.m_95699255(
                        c_82644596,
                        c_509678492.m_50411663(c_224991962).m_43755248().orElseThrow(() -> new IllegalStateException("Could not create record item stack."))
                    )
                    .m_57521111(C_17592268.m_72489512(), c_22499196);
            }
        }

        return c_32811432;
    }
}

