package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.resource.Identifier;

public abstract class C_16776919 {
    protected final Object2IntMap<String> f_67018764 = new Object2IntOpenHashMap<>();
    private final Map<String, Supplier<C_00455740>> f_36217620 = Maps.newHashMap();
    private final Map<String, C_50967849<?>> f_33219877;
    private final String f_26932686;

    protected C_16776919(String string) {
        this.f_26932686 = string;
        this.m_38279574();
        this.f_33219877 = this.m_89408898();
    }

    protected Map<String, C_50967849<?>> m_89408898() {
        Map<String, C_50967849<?>> map = Maps.newHashMap();
        List<C_00455740> list = Lists.newArrayList();

        for (Entry<String> entry : this.f_67018764.object2IntEntrySet()) {
            list.add(C_17592268.m_52813612(entry.getKey(), entry.getIntValue(), this.m_06657174(entry.getKey())));
        }

        C_00455740 c_00455740 = list.stream().reduce(C_17592268::m_88431945).get();
        C_07618270 c_07618270 = new C_07618270(this.f_26932686, c_00455740);

        for (String string : this.f_36217620.keySet()) {
            C_50967849<?> c_50967849;
            if (this.f_67018764.containsKey(string)) {
                c_50967849 = c_07618270.m_80659540(this.f_67018764.getInt(string));
            } else {
                c_50967849 = this.m_06657174(string).m_32019652(c_07618270).m_44626138(-1);
            }

            map.put(string, c_50967849);
        }

        return map;
    }

    public Set<String> m_27707196() {
        return this.f_33219877.keySet();
    }

    public C_50967849<?> m_87356508(C_17592268.C_73437414 c_73437414) {
        String string = c_73437414.m_39296074();
        return this.f_33219877.computeIfAbsent(string, string2 -> {
            throw new IllegalArgumentException("Unknown type: " + string);
        });
    }

    public C_50967849<?> m_12844247(C_17592268.C_73437414 c_73437414) {
        String string = c_73437414.m_39296074();
        C_50967849<?> c_50967849 = this.f_33219877.computeIfAbsent(string, string2 -> {
            throw new IllegalArgumentException("Unknown type: " + string);
        });
        return c_50967849 instanceof C_38778525.C_10384424
            ? c_50967849.m_96797657(-1).orElseThrow(() -> new IllegalStateException("Could not find choice type in the recursive type"))
            : c_50967849;
    }

    public C_00455740 m_06260595(String string) {
        return this.f_36217620.getOrDefault(string, () -> {
            throw new IllegalArgumentException("Unknown type: " + string);
        }).get();
    }

    public C_00455740 m_44095975(String string) {
        return this.f_67018764.containsKey(string) ? C_17592268.m_87122380(this.f_67018764.get(string)) : this.m_06657174(string);
    }

    protected C_00455740 m_06657174(String string) {
        return C_17592268.m_12792909(string, this.m_06260595(string));
    }

    public C_50967849<?> m_44483849(String string) {
        return this.m_93744930(C_17592268.f_56349174, string);
    }

    public C_50967849<?> m_74803327(String string) {
        return this.m_93744930(C_17592268.f_52617100, string);
    }

    public C_50967849<?> m_93744930(C_17592268.C_73437414 c_73437414, String string) {
        C_57879492.C_86853855<?> c_86853855 = this.m_86566201(c_73437414);
        if (!c_86853855.m_49908730().containsKey(string)) {
            throw new IllegalArgumentException("Data fixer not registered for: " + string + " in " + c_73437414.m_39296074());
        } else {
            return c_86853855.m_49908730().get(string);
        }
    }

    public C_57879492.C_86853855<?> m_86566201(C_17592268.C_73437414 c_73437414) {
        return this.m_12844247(c_73437414).m_16225006("id", -1).orElseThrow(() -> new IllegalArgumentException("Not a choice type"));
    }

    protected abstract void m_38279574();

    protected void m_79700567(Map<String, Supplier<C_00455740>> map, String string) {
        this.m_49239632(map, string, C_17592268::m_49224253);
    }

    protected void m_22822763(Map<String, Supplier<C_00455740>> map, String string, Function<String, C_00455740> function) {
        this.m_49239632(map, string, () -> function.apply(string));
    }

    protected void m_49239632(Map<String, Supplier<C_00455740>> map, String string, Supplier<C_00455740> supplier) {
        map.put(string, supplier);
    }

    protected void m_36778807(boolean bl, String string, Supplier<C_00455740> supplier) {
        this.f_36217620.put(string, supplier);
        if (bl && !this.f_67018764.containsKey(string)) {
            this.f_67018764.put(string, this.f_67018764.size());
        }
    }

    public static String m_37335615(String string) {
        return new Identifier(string).toString();
    }
}

