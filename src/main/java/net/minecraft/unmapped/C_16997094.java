package net.minecraft.unmapped;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import java.util.function.Supplier;

public class C_16997094 {
    private final Multimap<String, String> f_57421744;
    private final Supplier<String> f_36590237;
    private String f_21027908;

    public C_16997094() {
        this(HashMultimap.create(), () -> "");
    }

    public C_16997094(Multimap<String, String> multimap, Supplier<String> supplier) {
        this.f_57421744 = multimap;
        this.f_36590237 = supplier;
    }

    private String m_45865488() {
        if (this.f_21027908 == null) {
            this.f_21027908 = this.f_36590237.get();
        }

        return this.f_21027908;
    }

    public void m_42554070(String string) {
        this.f_57421744.put(this.m_45865488(), string);
    }

    public C_16997094 m_45572165(String string) {
        return new C_16997094(this.f_57421744, () -> this.m_45865488() + string);
    }

    public Multimap<String, String> m_35872246() {
        return ImmutableMultimap.copyOf(this.f_57421744);
    }
}

