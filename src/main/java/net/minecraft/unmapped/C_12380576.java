package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Direction;

public class C_12380576 extends C_44893374 {
    public C_12380576(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl, "EntityItemFrameDirectionFix", C_17592268.f_06849254, "minecraft:item_frame");
    }

    public NbtCompound m_30138046(NbtCompound nbtCompound) {
        nbtCompound.putByte("Facing", (byte)Direction.byIdHorizontal(nbtCompound.getByte("Facing")).getId());
        return nbtCompound;
    }

    @Override
    protected C_32811432<?> m_25970257(C_32811432<?> c_32811432) {
        return c_32811432.m_21880976(C_17592268.m_72489512(), this::m_30138046);
    }
}

