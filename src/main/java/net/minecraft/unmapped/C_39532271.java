package net.minecraft.unmapped;

import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public class C_39532271 {
    public static final C_39532271 CORE = m_44143964("core");
    public static final C_39532271 IDLE = m_44143964("idle");
    public static final C_39532271 WORK = m_44143964("work");
    public static final C_39532271 PLAY = m_44143964("play");
    public static final C_39532271 REST = m_44143964("rest");
    public static final C_39532271 MEET = m_44143964("meet");
    public static final C_39532271 PANIC = m_44143964("panic");
    public static final C_39532271 RAID = m_44143964("raid");
    public static final C_39532271 PRE_RAID = m_44143964("pre_raid");
    public static final C_39532271 HIDE = m_44143964("hide");
    private final String f_14767627;

    private C_39532271(String string) {
        this.f_14767627 = string;
    }

    public String m_74409072() {
        return this.f_14767627;
    }

    private static C_39532271 m_44143964(String string) {
        return Registry.f_56092622.m_30368144(new Identifier(string), new C_39532271(string));
    }

    @Override
    public String toString() {
        return this.m_74409072();
    }
}

