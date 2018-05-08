package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;

public class C_28155456 extends C_16776919 {
    public C_28155456() {
        super("V702");
    }

    protected static void m_70672754(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, String string) {
        c_16776919.m_49239632(map, string, () -> C_35606293.m_92805970(c_16776919));
    }

    @Override
    protected void m_38279574() {
        C_04470497.m_28321566(this, m_45499965(this), C_69176614.m_04362351(this));
    }

    protected static Map<String, Supplier<C_00455740>> m_45499965(C_16776919 c_16776919) {
        Map<String, Supplier<C_00455740>> map = C_13499916.m_48848231(c_16776919);
        m_70672754(c_16776919, map, "ZombieVillager");
        m_70672754(c_16776919, map, "Husk");
        return map;
    }
}

