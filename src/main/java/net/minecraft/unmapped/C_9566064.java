package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public class C_9566064 {
    public static final C_9566064 f_3897524 = m_8583886("empty").m_7766308(0, C_2900586.f_9760839).m_5265741();
    public static final C_9566064 f_5954771 = m_8583886("simple").m_7766308(5000, C_2900586.f_7235195).m_7766308(11000, C_2900586.f_1089227).m_5265741();
    public static final C_9566064 f_4061228 = m_8583886("villager_baby")
        .m_7766308(10, C_2900586.f_9760839)
        .m_7766308(3000, C_2900586.f_7763630)
        .m_7766308(6000, C_2900586.f_9760839)
        .m_7766308(11000, C_2900586.f_7763630)
        .m_7766308(13000, C_2900586.f_1089227)
        .m_5265741();
    public static final C_9566064 f_9954194 = m_8583886("villager_default")
        .m_7766308(10, C_2900586.f_9760839)
        .m_7766308(2000, C_2900586.f_7235195)
        .m_7766308(9000, C_2900586.f_2920290)
        .m_7766308(12000, C_2900586.f_9760839)
        .m_7766308(13000, C_2900586.f_1089227)
        .m_5265741();
    private final Map<C_2900586, C_8276666> f_2574929 = Maps.newHashMap();

    protected static C_9237459 m_8583886(String string) {
        C_9566064 c_9566064 = Registry.f_4612502.m_8185171(new Identifier(string), new C_9566064());
        return new C_9237459(c_9566064);
    }

    protected void m_4769681(C_2900586 c_2900586) {
        if (!this.f_2574929.containsKey(c_2900586)) {
            this.f_2574929.put(c_2900586, new C_8276666());
        }
    }

    protected C_8276666 m_7233474(C_2900586 c_2900586) {
        return this.f_2574929.get(c_2900586);
    }

    protected List<C_8276666> m_3449172(C_2900586 c_2900586) {
        return this.f_2574929.entrySet().stream().filter(entry -> entry.getKey() != c_2900586).map(Entry::getValue).collect(Collectors.toList());
    }

    public C_2900586 m_4354396(int i) {
        return this.f_2574929
            .entrySet()
            .stream()
            .max(Comparator.comparingDouble(entry -> entry.getValue().m_5673510(i)))
            .map(Entry::getKey)
            .orElse(C_2900586.f_9760839);
    }
}

