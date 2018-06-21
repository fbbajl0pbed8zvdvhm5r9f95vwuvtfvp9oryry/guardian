package net.minecraft.unmapped;

public class C_81127337 extends C_44893374 {
    public C_81127337(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl, "BlockEntityBlockStateFix", C_17592268.f_52617100, "minecraft:piston");
    }

    @Override
    protected C_32811432<?> m_25970257(C_32811432<?> c_32811432) {
        C_50967849<?> c_50967849 = this.m_25473915().m_74803327("minecraft:piston");
        C_50967849<?> c_509678492 = c_50967849.m_14105428("blockState");
        C_82644596<?> c_82644596 = C_17592268.m_30143339("blockState", c_509678492);
        C_22499196<?> c_22499196 = c_32811432.m_13619890(C_17592268.m_72489512());
        int i = c_22499196.m_62446335("blockId");
        c_22499196 = c_22499196.m_02104771("blockId");
        int j = c_22499196.m_62446335("blockData") & 15;
        c_22499196 = c_22499196.m_02104771("blockData");
        C_22499196<?> c_224991962 = C_80754635.m_46884624(i << 4 | j);
        C_32811432<?> c_328114322 = c_50967849.m_02018918(c_32811432.m_50879930())
            .orElseThrow(() -> new IllegalStateException("Could not create new piston block entity."));
        return c_328114322.m_57521111(C_17592268.m_72489512(), c_22499196)
            .m_95699255(
                c_82644596,
                c_509678492.m_50411663(c_224991962).m_43755248().orElseThrow(() -> new IllegalStateException("Could not parse newly created block state tag."))
            );
    }
}

