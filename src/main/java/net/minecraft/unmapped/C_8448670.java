package net.minecraft.unmapped;

import java.util.Optional;

public class C_8448670 extends C_2182729 {
    public C_8448670(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    protected C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_6724949().m_2073957(C_3580359.f_6861002);
        C_4742812<?> c_4742812 = c_9475358.m_7558365("Level");
        return this.m_2540837(
            "HeightmapRenamingFix",
            c_9475358,
            c_2062529 -> c_2062529.m_4467880(c_4742812, c_2062529x -> c_2062529x.m_9613191(C_3580359.m_4619061(), this::m_4335130))
        );
    }

    private C_8215692<?> m_4335130(C_8215692<?> c_8215692) {
        Optional<? extends C_8215692<?>> optional = c_8215692.m_4434135("Heightmaps");
        if (!optional.isPresent()) {
            return c_8215692;
        }

        C_8215692<?> c_82156922 = (C_8215692<?>)optional.get();
        Optional<? extends C_8215692<?>> optional2 = c_82156922.m_4434135("LIQUID");
        if (optional2.isPresent()) {
            c_82156922 = c_82156922.m_4282120("LIQUID");
            c_82156922 = c_82156922.m_8354728("WORLD_SURFACE_WG", (C_8215692<?>)optional2.get());
        }

        Optional<? extends C_8215692<?>> optional3 = c_82156922.m_4434135("SOLID");
        if (optional3.isPresent()) {
            c_82156922 = c_82156922.m_4282120("SOLID");
            c_82156922 = c_82156922.m_8354728("OCEAN_FLOOR_WG", (C_8215692<?>)optional3.get());
            c_82156922 = c_82156922.m_8354728("OCEAN_FLOOR", (C_8215692<?>)optional3.get());
        }

        Optional<? extends C_8215692<?>> optional4 = c_82156922.m_4434135("LIGHT");
        if (optional4.isPresent()) {
            c_82156922 = c_82156922.m_4282120("LIGHT");
            c_82156922 = c_82156922.m_8354728("LIGHT_BLOCKING", (C_8215692<?>)optional4.get());
        }

        Optional<? extends C_8215692<?>> optional5 = c_82156922.m_4434135("RAIN");
        if (optional5.isPresent()) {
            c_82156922 = c_82156922.m_4282120("RAIN");
            c_82156922 = c_82156922.m_8354728("MOTION_BLOCKING", (C_8215692<?>)optional5.get());
            c_82156922 = c_82156922.m_8354728("MOTION_BLOCKING_NO_LEAVES", (C_8215692<?>)optional5.get());
        }

        return c_8215692.m_8354728("Heightmaps", c_82156922);
    }
}

