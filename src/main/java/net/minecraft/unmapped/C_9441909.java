package net.minecraft.unmapped;

import net.minecraft.util.Utils;

public class C_9441909 extends C_6128795 {
    public C_9441909(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl, "BlockEntityBannerColorFix", C_3580359.f_2715054, "minecraft:banner");
    }

    public C_8215692<?> m_9888902(C_8215692<?> c_8215692) {
        c_8215692 = c_8215692.m_3332863("Base", c_8215692x -> c_8215692x.m_2000097(15 - c_8215692x.m_2261361(0).intValue()));
        return c_8215692.m_3332863(
            "Patterns",
            c_8215692x -> Utils.m_3498235(
                c_8215692x.m_3199031()
                    .map(
                        stream -> stream.map(
                            c_8215692xx -> c_8215692xx.m_3332863("Color", c_8215692xxx -> c_8215692xxx.m_2000097(15 - c_8215692xxx.m_2261361(0).intValue()))
                        )
                    )
                    .map(c_8215692x::m_9862181),
                c_8215692x
            )
        );
    }

    @Override
    protected C_2062529<?> m_1233574(C_2062529<?> c_2062529) {
        return c_2062529.m_9613191(C_3580359.m_4619061(), this::m_9888902);
    }
}

