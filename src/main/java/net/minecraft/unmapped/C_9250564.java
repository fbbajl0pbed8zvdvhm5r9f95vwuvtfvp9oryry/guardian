package net.minecraft.unmapped;

public class C_9250564 extends C_6128795 {
    public C_9250564(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl, "Colorless shulker entity fix", C_3580359.f_1648932, "minecraft:shulker");
    }

    @Override
    protected C_2062529<?> m_1233574(C_2062529<?> c_2062529) {
        return c_2062529.m_9613191(C_3580359.m_4619061(), nbtCompound -> {
            if (nbtCompound.getByte("Color") == 10) {
                nbtCompound.putByte("Color", (byte)16);
            }

            return nbtCompound;
        });
    }
}

