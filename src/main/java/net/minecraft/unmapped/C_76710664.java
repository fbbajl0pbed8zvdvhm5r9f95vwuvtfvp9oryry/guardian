package net.minecraft.unmapped;

import java.util.Optional;

public class C_76710664 extends C_78351241 {
    public C_76710664(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    protected C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_72622138().m_12844247(C_17592268.f_90491188);
        C_82644596<?> c_82644596 = c_50967849.m_75424284("Level");
        return this.m_72574737(
            "HeightmapRenamingFix",
            c_50967849,
            c_32811432 -> c_32811432.m_93288156(c_82644596, c_32811432x -> c_32811432x.m_21880976(C_17592268.m_72489512(), this::m_22498019))
        );
    }

    private C_22499196<?> m_22498019(C_22499196<?> c_22499196) {
        Optional<? extends C_22499196<?>> optional = c_22499196.m_58132698("Heightmaps");
        if (!optional.isPresent()) {
            return c_22499196;
        }

        C_22499196<?> c_224991962 = (C_22499196<?>)optional.get();
        Optional<? extends C_22499196<?>> optional2 = c_224991962.m_58132698("LIQUID");
        if (optional2.isPresent()) {
            c_224991962 = c_224991962.m_02104771("LIQUID");
            c_224991962 = c_224991962.m_19569765("WORLD_SURFACE_WG", (C_22499196<?>)optional2.get());
        }

        Optional<? extends C_22499196<?>> optional3 = c_224991962.m_58132698("SOLID");
        if (optional3.isPresent()) {
            c_224991962 = c_224991962.m_02104771("SOLID");
            c_224991962 = c_224991962.m_19569765("OCEAN_FLOOR_WG", (C_22499196<?>)optional3.get());
            c_224991962 = c_224991962.m_19569765("OCEAN_FLOOR", (C_22499196<?>)optional3.get());
        }

        Optional<? extends C_22499196<?>> optional4 = c_224991962.m_58132698("LIGHT");
        if (optional4.isPresent()) {
            c_224991962 = c_224991962.m_02104771("LIGHT");
            c_224991962 = c_224991962.m_19569765("LIGHT_BLOCKING", (C_22499196<?>)optional4.get());
        }

        Optional<? extends C_22499196<?>> optional5 = c_224991962.m_58132698("RAIN");
        if (optional5.isPresent()) {
            c_224991962 = c_224991962.m_02104771("RAIN");
            c_224991962 = c_224991962.m_19569765("MOTION_BLOCKING", (C_22499196<?>)optional5.get());
            c_224991962 = c_224991962.m_19569765("MOTION_BLOCKING_NO_LEAVES", (C_22499196<?>)optional5.get());
        }

        return c_22499196.m_19569765("Heightmaps", c_224991962);
    }
}

