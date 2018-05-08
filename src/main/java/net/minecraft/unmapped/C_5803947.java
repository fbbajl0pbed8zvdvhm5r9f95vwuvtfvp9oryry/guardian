package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;

public class C_5803947 extends C_2367458 {
    public C_5803947() {
        super("V143");
    }

    @Override
    protected void m_9493160() {
        C_7684347.m_7887164(this, m_0922263(this), C_1585647.m_6609900(this));
    }

    protected static Map<String, Supplier<C_4932706>> m_0922263(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = C_3271582.m_6299952(c_2367458);
        map.remove("TippedArrow");
        return map;
    }
}

