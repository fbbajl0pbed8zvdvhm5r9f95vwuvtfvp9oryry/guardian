package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Direction;

public class C_6120550 extends C_6128795 {
    public C_6120550(int i, boolean bl) {
        super(i, bl, "EntityItemFrameDirectionFix", C_3580359.f_1648932, "minecraft:item_frame");
    }

    public NbtCompound m_5772393(NbtCompound nbtCompound) {
        nbtCompound.putByte("Facing", (byte)Direction.byIdHorizontal(nbtCompound.getByte("Facing")).getId());
        return nbtCompound;
    }

    @Override
    protected C_2062529<?> m_1233574(C_2062529<?> c_2062529) {
        C_4742812<NbtCompound> c_4742812 = C_3580359.m_3300846().m_5629522();
        NbtCompound nbtCompound = c_2062529.m_9099615(c_4742812);
        return c_2062529.m_1112527(c_4742812, this.m_5772393(nbtCompound));
    }
}

