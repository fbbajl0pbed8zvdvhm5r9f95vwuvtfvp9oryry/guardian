package net.minecraft.unmapped;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class C_0056430 {
    public static final C_9538272 f_0863627 = new C_9538272();
    private final C_0056430.C_7345109 f_4853359;

    public C_0056430(C_0056430.C_7345109 c_7345109) {
        this.f_4853359 = c_7345109;
    }

    public C_0056430.C_7345109 m_3303609() {
        return this.f_4853359;
    }

    @Environment(EnvType.CLIENT)
    public enum C_7345109 {
        f_6566469("none"),
        f_4140663("partial"),
        f_9037146("full");

        private static final Map<String, C_0056430.C_7345109> f_8570336 = Arrays.stream(values())
            .collect(Collectors.toMap(C_0056430.C_7345109::m_0438777, c_7345109 -> (C_0056430.C_7345109)c_7345109));
        private final String f_1447685;

        C_7345109(String string) {
            this.f_1447685 = string;
        }

        public String m_0438777() {
            return this.f_1447685;
        }

        public static C_0056430.C_7345109 m_1686050(String string) {
            return f_8570336.getOrDefault(string, f_6566469);
        }
    }
}

