package net.minecraft.unmapped;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import java.util.function.Supplier;

public class C_1059317 {
    private final Multimap<String, String> f_9667440;
    private final Supplier<String> f_9290858;
    private String f_2380852;

    public C_1059317() {
        this(HashMultimap.create(), () -> "");
    }

    public C_1059317(Multimap<String, String> multimap, Supplier<String> supplier) {
        this.f_9667440 = multimap;
        this.f_9290858 = supplier;
    }

    private String m_5525320() {
        if (this.f_2380852 == null) {
            this.f_2380852 = this.f_9290858.get();
        }

        return this.f_2380852;
    }

    public void m_8785516(String string) {
        this.f_9667440.put(this.m_5525320(), string);
    }

    public C_1059317 m_8655495(String string) {
        return new C_1059317(this.f_9667440, () -> this.m_5525320() + string);
    }

    public Multimap<String, String> m_2133341() {
        return ImmutableMultimap.copyOf(this.f_9667440);
    }
}

