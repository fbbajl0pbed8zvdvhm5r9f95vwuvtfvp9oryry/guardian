package net.minecraft.unmapped;

import net.minecraft.util.math.Direction;

public class C_6120550 extends C_6128795 {
    public C_6120550(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl, "EntityItemFrameDirectionFix", C_3580359.f_1648932, "minecraft:item_frame");
    }

    public C_8215692<?> m_5772393(C_8215692<?> c_8215692) {
        return c_8215692.m_8354728("Facing", c_8215692.m_5470005((byte)Direction.byIdHorizontal(c_8215692.m_2926390("Facing")).getId()));
    }

    @Override
    protected C_2062529<?> m_1233574(C_2062529<?> c_2062529) {
        return c_2062529.m_9613191(C_3580359.m_4619061(), this::m_5772393);
    }
}

