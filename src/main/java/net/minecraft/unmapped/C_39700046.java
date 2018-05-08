package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_39700046 extends NamespacedSchema {
    public C_39700046() {
        super("V1483");
    }

    @Override
    protected void m_38279574() {
        C_27997083.m_66203678(this, m_81552862(this), C_15042954.m_20991894(this));
    }

    protected static Map<String, Supplier<C_00455740>> m_81552862(C_16776919 c_16776919) {
        Map<String, Supplier<C_00455740>> map = C_04409523.m_02339857(c_16776919);
        map.put("minecraft:pufferfish", map.remove("minecraft:puffer_fish"));
        return map;
    }
}

