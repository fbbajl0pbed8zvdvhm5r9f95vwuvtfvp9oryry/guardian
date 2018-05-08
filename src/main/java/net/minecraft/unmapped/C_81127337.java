package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;

public class C_81127337 extends C_44893374 {
    public C_81127337(int i, boolean bl) {
        super(i, bl, "BlockEntityBlockStateFix", C_17592268.f_52617100, "minecraft:piston");
    }

    @Override
    protected C_32811432<?> m_25970257(C_32811432<?> c_32811432) {
        C_82644596<NbtCompound> c_82644596 = C_17592268.m_30097819().m_83153719();
        C_50967849<?> c_50967849 = this.m_25473915().m_74803327("minecraft:piston");
        C_50967849<?> c_509678492 = c_50967849.m_14105428("blockState");
        C_82644596<?> c_826445962 = C_17592268.m_30143339("blockState", c_50967849);
        NbtCompound nbtCompound = c_32811432.m_13619890(c_82644596);
        int i = nbtCompound.getInt("blockId");
        nbtCompound.remove("blockId");
        int j = nbtCompound.getInt("blockData") & 15;
        nbtCompound.remove("blockData");
        NbtCompound nbtCompound2 = C_80754635.m_46884624(i << 4 | j);
        C_32811432<?> c_328114322 = c_50967849.m_02018918().orElseThrow(() -> new IllegalStateException("Could not create new piston block entity."));
        return c_328114322.m_57521111(c_82644596, nbtCompound)
            .m_95699255(
                c_826445962,
                c_509678492.m_85950793(nbtCompound2)
                    .m_43755248()
                    .orElseThrow(() -> new IllegalStateException("Could not parse newly created block state tag."))
            );
    }
}

