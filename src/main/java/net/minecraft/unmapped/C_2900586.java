package net.minecraft.unmapped;

import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public class C_2900586 {
    public static final C_2900586 f_7588719 = m_8277572("core");
    public static final C_2900586 f_9760839 = m_8277572("idle");
    public static final C_2900586 f_7235195 = m_8277572("work");
    public static final C_2900586 f_7763630 = m_8277572("play");
    public static final C_2900586 f_1089227 = m_8277572("rest");
    public static final C_2900586 f_2920290 = m_8277572("meet");
    public static final C_2900586 f_5347650 = m_8277572("panic");
    private final String f_9898468;

    private C_2900586(String string) {
        this.f_9898468 = string;
    }

    public String m_9305638() {
        return this.f_9898468;
    }

    private static C_2900586 m_8277572(String string) {
        return Registry.f_9914554.m_8185171(new Identifier(string), new C_2900586(string));
    }

    @Override
    public String toString() {
        return this.m_9305638();
    }
}

