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

public abstract class C_2367458 {
    protected final Object2IntMap<String> f_3053362 = new Object2IntOpenHashMap<>();
    private final Map<String, Supplier<C_4932706>> f_3336207 = Maps.newHashMap();
    private final Map<String, C_9475358<?>> f_2970603;
    private final String f_5486476;

    protected C_2367458(String string) {
        this.f_5486476 = string;
        this.m_9493160();
        this.f_2970603 = this.m_6315097();
    }

    protected Map<String, C_9475358<?>> m_6315097() {
        Map<String, C_9475358<?>> map = Maps.newHashMap();
        List<C_4932706> list = Lists.newArrayList();

        for (Entry<String> entry : this.f_3053362.object2IntEntrySet()) {
            list.add(C_3580359.m_4721363(entry.getKey(), entry.getIntValue(), this.m_2283612(entry.getKey())));
        }

        C_4932706 c_4932706 = list.stream().reduce(C_3580359::m_8327565).get();
        C_2647136 c_2647136 = new C_2647136(this.f_5486476, c_4932706);

        for (String string : this.f_3336207.keySet()) {
            C_9475358<?> c_9475358;
            if (this.f_3053362.containsKey(string)) {
                c_9475358 = c_2647136.apply(this.f_3053362.getInt(string));
            } else {
                c_9475358 = this.m_2283612(string).m_7227092(c_2647136).apply(-1);
            }

            map.put(string, c_9475358);
        }

        return map;
    }

    public Set<String> m_0990183() {
        return this.f_2970603.keySet();
    }

    public C_9475358<?> m_5643107(C_3580359.C_4939535 c_4939535) {
        String string = c_4939535.typeName();
        return this.f_2970603.computeIfAbsent(string, string2 -> {
            throw new IllegalArgumentException("Unknown type: " + string);
        });
    }

    public C_9475358<?> m_2073957(C_3580359.C_4939535 c_4939535) {
        String string = c_4939535.typeName();
        C_9475358<?> c_9475358 = this.f_2970603.computeIfAbsent(string, string2 -> {
            throw new IllegalArgumentException("Unknown type: " + string);
        });
        return c_9475358 instanceof C_9978253.C_5636018
            ? c_9475358.m_9558799(-1).orElseThrow(() -> new IllegalStateException("Could not find choice type in the recursive type"))
            : c_9475358;
    }

    public C_4932706 m_1547047(String string) {
        return this.f_3336207.getOrDefault(string, () -> {
            throw new IllegalArgumentException("Unknown type: " + string);
        }).get();
    }

    public C_4932706 m_3288887(String string) {
        return this.f_3053362.containsKey(string) ? C_3580359.m_6597691(this.f_3053362.get(string)) : this.m_2283612(string);
    }

    protected C_4932706 m_2283612(String string) {
        return C_3580359.m_1659188(string, this.m_1547047(string));
    }

    public C_9475358<?> m_4010981(String string) {
        return this.m_6278252(C_3580359.f_5351318, string);
    }

    public C_9475358<?> m_4560934(String string) {
        return this.m_6278252(C_3580359.f_2715054, string);
    }

    public C_9475358<?> m_6278252(C_3580359.C_4939535 c_4939535, String string) {
        C_9100291.C_1267420<?> c_1267420 = this.m_9798566(c_4939535);
        if (!c_1267420.m_9153264().containsKey(string)) {
            throw new IllegalArgumentException("Data fixer not registered for: " + string + " in " + c_4939535.typeName());
        } else {
            return c_1267420.m_9153264().get(string);
        }
    }

    public C_9100291.C_1267420<?> m_9798566(C_3580359.C_4939535 c_4939535) {
        return this.m_2073957(c_4939535).m_6137936("id", -1).orElseThrow(() -> new IllegalArgumentException("Not a choice type"));
    }

    protected abstract void m_9493160();

    protected void m_6828827(Map<String, Supplier<C_4932706>> map, String string) {
        this.m_4735297(map, string, C_3580359::m_7046980);
    }

    protected void m_1827204(Map<String, Supplier<C_4932706>> map, String string, Function<String, C_4932706> function) {
        this.m_4735297(map, string, () -> function.apply(string));
    }

    protected void m_4735297(Map<String, Supplier<C_4932706>> map, String string, Supplier<C_4932706> supplier) {
        map.put(string, supplier);
    }

    protected void m_7997887(boolean bl, String string, Supplier<C_4932706> supplier) {
        this.f_3336207.put(string, supplier);
        if (bl && !this.f_3053362.containsKey(string)) {
            this.f_3053362.put(string, this.f_3053362.size());
        }
    }

    public static String m_3583339(String string) {
        return new Identifier(string).toString();
    }
}

