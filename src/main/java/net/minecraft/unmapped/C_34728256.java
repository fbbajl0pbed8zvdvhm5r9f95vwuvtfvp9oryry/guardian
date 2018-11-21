package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.resource.Identifier;

public class C_34728256 {
    private final Map<Identifier, C_79288707> f_37047281 = Maps.newHashMap();

    public C_34728256() {
        this.m_22534828(C_79288707.f_42630042);
    }

    public void m_22534828(C_79288707 c_79288707) {
        this.f_37047281.put(c_79288707.m_82500398(), c_79288707);
    }

    public C_79288707 m_18263858(Identifier identifier) {
        C_79288707 c_79288707 = this.f_37047281.get(identifier);
        return c_79288707 != null ? c_79288707 : C_79288707.f_42630042;
    }
}

