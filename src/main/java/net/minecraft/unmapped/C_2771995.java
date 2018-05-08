package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_2771995 extends NamespacedSchema {
    @Override
    protected void m_9493160() {
        m_3009997(this, C_3683466.m_3514547(this), C_3173200.m_0869962(this));
    }

    public static void m_3009997(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, Map<String, Supplier<C_4932706>> map2) {
        C_9327245.m_3713781(c_2367458, map, map2);
        c_2367458.m_7997887(false, "hotbar", () -> C_3580359.m_5990017(C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458))));
    }
}

