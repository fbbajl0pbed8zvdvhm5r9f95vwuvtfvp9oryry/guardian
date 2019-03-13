package net.minecraft.unmapped;

import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public class C_39532271 {
    public static final C_39532271 f_60887433 = m_44143964("core");
    public static final C_39532271 f_45848307 = m_44143964("idle");
    public static final C_39532271 f_73875793 = m_44143964("work");
    public static final C_39532271 f_80471192 = m_44143964("rest");
    public static final C_39532271 f_37108150 = m_44143964("meet");
    public static final C_39532271 f_11008149 = m_44143964("panic");
    private final String f_14767627;

    private C_39532271(String string) {
        this.f_14767627 = string;
    }

    private static C_39532271 m_44143964(String string) {
        return Registry.f_56092622.m_30368144(new Identifier(string), new C_39532271(string));
    }
}

