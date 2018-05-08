package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.fixes.ItemIdFix;

public class C_26584199 extends C_44893374 {
    public C_26584199(int i, boolean bl) {
        super(i, bl, "BlockEntityJukeboxFix", C_17592268.f_52617100, "minecraft:jukebox");
    }

    @Override
    protected C_32811432<?> m_25970257(C_32811432<?> c_32811432) {
        C_50967849<?> c_50967849 = this.m_72622138().m_74803327("minecraft:jukebox");
        C_50967849<?> c_509678492 = c_50967849.m_14105428("RecordItem");
        C_82644596<?> c_82644596 = C_17592268.m_30143339("RecordItem", c_509678492);
        C_82644596<NbtCompound> c_826445962 = C_17592268.m_30097819().m_83153719();
        NbtCompound nbtCompound = c_32811432.m_13619890(c_826445962);
        int i = nbtCompound.getInt("Record");
        if (i > 0) {
            nbtCompound.remove("Record");
            String string = C_37931705.m_24001424(ItemIdFix.m_54831254(i), 0);
            if (string != null) {
                NbtCompound nbtCompound2 = new NbtCompound();
                nbtCompound2.putString("id", string);
                nbtCompound2.putByte("Count", (byte)1);
                return c_32811432.m_95699255(
                        c_82644596,
                        c_509678492.m_85950793(nbtCompound2).m_43755248().orElseThrow(() -> new IllegalStateException("Could not create record item stack."))
                    )
                    .m_57521111(c_826445962, nbtCompound);
            }
        }

        return c_32811432;
    }
}

