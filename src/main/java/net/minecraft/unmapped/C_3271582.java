package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;

public class C_3271582 extends C_2367458 {
    public C_3271582() {
        super("V107");
    }

    @Override
    protected void m_9493160() {
        C_6679075.m_9231383(this, m_6299952(this), C_1585647.m_6609900(this));
    }

    protected static Map<String, Supplier<C_4932706>> m_6299952(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = C_0555610.m_4992576(c_2367458);
        map.remove("Minecart");
        return map;
    }
}

