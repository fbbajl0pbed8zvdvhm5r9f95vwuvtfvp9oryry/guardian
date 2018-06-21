package net.minecraft.unmapped;

import net.minecraft.util.math.Direction;

public class C_12380576 extends C_44893374 {
    public C_12380576(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl, "EntityItemFrameDirectionFix", C_17592268.f_06849254, "minecraft:item_frame");
    }

    public C_22499196<?> m_30138046(C_22499196<?> c_22499196) {
        return c_22499196.m_19569765("Facing", c_22499196.m_39078229((byte)Direction.byIdHorizontal(c_22499196.m_47825650("Facing")).getId()));
    }

    @Override
    protected C_32811432<?> m_25970257(C_32811432<?> c_32811432) {
        return c_32811432.m_21880976(C_17592268.m_72489512(), this::m_30138046);
    }
}

