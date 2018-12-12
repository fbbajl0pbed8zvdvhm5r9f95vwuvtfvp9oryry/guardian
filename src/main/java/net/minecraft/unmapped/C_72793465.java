package net.minecraft.unmapped;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class C_72793465 {
    public static final C_08714030 f_06525049 = new C_08714030();
    private final C_72793465.C_68748726 f_60401625;

    public C_72793465(C_72793465.C_68748726 c_68748726) {
        this.f_60401625 = c_68748726;
    }

    public C_72793465.C_68748726 m_32654361() {
        return this.f_60401625;
    }

    @Environment(EnvType.CLIENT)
    public enum C_68748726 {
        NONE("none"),
        PARTIAL("partial"),
        FULL("full");

        private static final Map<String, C_72793465.C_68748726> f_14220731 = Arrays.stream(values())
            .collect(Collectors.toMap(C_72793465.C_68748726::m_67351772, c_68748726 -> (C_72793465.C_68748726)c_68748726));
        private final String f_20990421;

        C_68748726(String string) {
            this.f_20990421 = string;
        }

        public String m_67351772() {
            return this.f_20990421;
        }

        public static C_72793465.C_68748726 m_53839266(String string) {
            return f_14220731.getOrDefault(string, NONE);
        }
    }
}

