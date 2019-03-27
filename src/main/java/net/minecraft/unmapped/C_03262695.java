package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public class C_03262695 {
    public static final C_03262695 f_06549581 = m_67625691("empty").m_73146920(0, C_39532271.IDLE).m_73247551();
    public static final C_03262695 f_98150033 = m_67625691("simple").m_73146920(5000, C_39532271.WORK).m_73146920(11000, C_39532271.REST).m_73247551();
    public static final C_03262695 f_98201099 = m_67625691("villager_baby")
        .m_73146920(10, C_39532271.IDLE)
        .m_73146920(3000, C_39532271.PLAY)
        .m_73146920(6000, C_39532271.IDLE)
        .m_73146920(11000, C_39532271.PLAY)
        .m_73146920(13000, C_39532271.REST)
        .m_73247551();
    public static final C_03262695 f_29284085 = m_67625691("villager_default")
        .m_73146920(10, C_39532271.IDLE)
        .m_73146920(2000, C_39532271.WORK)
        .m_73146920(9000, C_39532271.MEET)
        .m_73146920(12000, C_39532271.IDLE)
        .m_73146920(13000, C_39532271.REST)
        .m_73247551();
    private final Map<C_39532271, C_34292371> f_45941174 = Maps.newHashMap();

    protected static C_62243747 m_67625691(String string) {
        C_03262695 c_03262695 = Registry.f_27488096.m_30368144(new Identifier(string), new C_03262695());
        return new C_62243747(c_03262695);
    }

    protected void m_16099664(C_39532271 c_39532271) {
        if (!this.f_45941174.containsKey(c_39532271)) {
            this.f_45941174.put(c_39532271, new C_34292371());
        }
    }

    protected C_34292371 m_76783539(C_39532271 c_39532271) {
        return this.f_45941174.get(c_39532271);
    }

    protected List<C_34292371> m_26556390(C_39532271 c_39532271) {
        return this.f_45941174.entrySet().stream().filter(entry -> entry.getKey() != c_39532271).map(Entry::getValue).collect(Collectors.toList());
    }

    public C_39532271 m_34556641(int i) {
        return this.f_45941174
            .entrySet()
            .stream()
            .max(Comparator.comparingDouble(entry -> entry.getValue().m_95462784(i)))
            .map(Entry::getKey)
            .orElse(C_39532271.IDLE);
    }
}

