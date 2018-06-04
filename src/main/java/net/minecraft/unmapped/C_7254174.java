package net.minecraft.unmapped;

public class C_7254174 extends C_6128795 {
    public C_7254174(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl, "BlockEntityKeepPacked", C_3580359.f_2715054, "DUMMY");
    }

    @Override
    protected C_2062529<?> m_1233574(C_2062529<?> c_2062529) {
        return c_2062529.m_9613191(C_3580359.m_4619061(), nbtCompound -> {
            nbtCompound.putBoolean("keepPacked", true);
            return nbtCompound;
        });
    }
}

