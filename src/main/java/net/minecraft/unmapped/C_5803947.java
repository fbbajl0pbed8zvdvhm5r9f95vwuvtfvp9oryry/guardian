package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;

public class C_5803947 extends C_2367458 {
    public C_5803947(int i, C_2367458 c_2367458) {
        super(i, c_2367458);
    }

    @Override
    protected Map<String, Supplier<C_4932706>> m_0961383(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = super.m_0961383(c_2367458);
        map.remove("TippedArrow");
        return map;
    }
}

