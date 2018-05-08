package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Direction;

public class C_12380576 extends C_44893374 {
    public C_12380576(int i, boolean bl) {
        super(i, bl, "EntityItemFrameDirectionFix", C_17592268.f_06849254, "minecraft:item_frame");
    }

    public NbtCompound m_30138046(NbtCompound nbtCompound) {
        nbtCompound.putByte("Facing", (byte)Direction.byIdHorizontal(nbtCompound.getByte("Facing")).getId());
        return nbtCompound;
    }

    @Override
    protected C_32811432<?> m_25970257(C_32811432<?> c_32811432) {
        C_82644596<NbtCompound> c_82644596 = C_17592268.m_30097819().m_83153719();
        NbtCompound nbtCompound = c_32811432.m_13619890(c_82644596);
        return c_32811432.m_57521111(c_82644596, this.m_30138046(nbtCompound));
    }
}

